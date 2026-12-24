package com.lifeos.service;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.lifeos.dto.CreateDocumentRequest;
import com.lifeos.dto.DocumentResponse;
import com.lifeos.dto.UpdateDocumentRequest;
import com.lifeos.entity.Document;
import com.lifeos.entity.Party;
import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.EntityType;
import com.lifeos.enums.TimelineEventType;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.exception.InvalidRequestException;
import com.lifeos.exception.ResourceNotFoundException;
import com.lifeos.repository.DocumentRepository;
import com.lifeos.repository.PartyRepository;
import com.lifeos.repository.WorkspaceScope;
import com.lifeos.storage.DocumentStorage;
import com.lifeos.storage.DocumentStorage.StoredFile;

@Service
public class DocumentServiceImpl implements DocumentService {

	private static final Logger log = LoggerFactory.getLogger(DocumentServiceImpl.class);

	private static final int MAX_TITLE_LENGTH = 200;
	private static final int MAX_FILENAME_LENGTH = 255;
	private static final int MAX_CONTENT_TYPE_LENGTH = 200;

	private final DocumentRepository documentRepository;
	private final PartyRepository partyRepository;
	private final TagService tagService;
	private final DocumentStorage documentStorage;
	private final WorkspaceAccessService workspaceAccessService;
	private final TimelineService timelineService;

	public DocumentServiceImpl(
			DocumentRepository documentRepository,
			PartyRepository partyRepository,
			TagService tagService,
			DocumentStorage documentStorage,
			WorkspaceAccessService workspaceAccessService,
			TimelineService timelineService) {
		this.documentRepository = documentRepository;
		this.partyRepository = partyRepository;
		this.tagService = tagService;
		this.documentStorage = documentStorage;
		this.workspaceAccessService = workspaceAccessService;
		this.timelineService = timelineService;
	}

	@Override
	@Transactional
	public DocumentResponse uploadDocument(Long userId, CreateDocumentRequest request, MultipartFile file) {
		Long workspaceId = request.workspaceId();
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.MEMBER);
		if (file.isEmpty()) {
			throw new InvalidRequestException("The file is empty");
		}

		String filename = filenameOf(file);
		Document document = new Document();
		document.setWorkspace(actor.getWorkspace());
		document.setTitle(StringUtils.hasText(request.title()) ? request.title()
				: truncate(filename, MAX_TITLE_LENGTH));
		document.setDescription(request.description());
		document.setOriginalFilename(filename);
		document.setContentType(contentTypeOf(file));
		document.setUploadedBy(findUploader(workspaceId, request.uploadedByPartyId()));
		document.setTags(tagService.resolveTags(workspaceId, request.tagIds()));

		StoredFile stored = store(workspaceId, file);
		document.setStoragePath(stored.path());
		document.setFileSize(stored.size());
		document.setChecksum(stored.checksum());
		documentRepository.save(document);

		timelineService.record(actor, TimelineEventType.DOCUMENT_UPLOADED, EntityType.DOCUMENT, document.getId(),
				"Document uploaded", "Uploaded document: " + document.getTitle());
		return DocumentResponse.from(document);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<DocumentResponse> searchDocuments(Long userId, Long workspaceId, Long tagId, String query,
			Pageable pageable) {
		if (workspaceId != null) {
			workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.VIEWER);
		}
		Specification<Document> filter = WorkspaceScope.<Document>visibleTo(userId)
				.and(WorkspaceScope.inWorkspace(workspaceId))
				.and(WorkspaceScope.containsText(query, "title", "description", "originalFilename"))
				.and((root, criteria, builder) -> tagId == null ? null
						: builder.equal(root.join("tags").get("id"), tagId));
		return documentRepository
				.findAll(filter, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
						Sort.by("id").descending()))
				.map(DocumentResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public DocumentResponse getDocument(Long userId, Long documentId) {
		Document document = find(documentId);
		requireRole(userId, document, WorkspaceRole.VIEWER);
		return DocumentResponse.from(document);
	}

	@Override
	@Transactional(readOnly = true)
	public DocumentContent getContent(Long userId, Long documentId) {
		Document document = find(documentId);
		requireRole(userId, document, WorkspaceRole.VIEWER);
		return new DocumentContent(DocumentResponse.from(document), documentStorage.load(document.getStoragePath()));
	}

	@Override
	@Transactional
	public DocumentResponse updateDocument(Long userId, Long documentId, UpdateDocumentRequest request) {
		Document document = find(documentId);
		WorkspaceMember actor = requireRole(userId, document, WorkspaceRole.MEMBER);
		document.setTitle(request.title());
		document.setDescription(request.description());
		document.setTags(tagService.resolveTags(document.getWorkspace().getId(), request.tagIds()));

		timelineService.record(actor, TimelineEventType.DOCUMENT_UPDATED, EntityType.DOCUMENT, documentId,
				"Document updated", "Updated document: " + document.getTitle());
		return DocumentResponse.from(document);
	}

	@Override
	@Transactional
	public void deleteDocument(Long userId, Long documentId) {
		Document document = find(documentId);
		WorkspaceMember actor = requireRole(userId, document, WorkspaceRole.MEMBER);

		timelineService.record(actor, TimelineEventType.DOCUMENT_DELETED, EntityType.DOCUMENT, documentId,
				"Document deleted", "Deleted document: " + document.getTitle());
		documentRepository.delete(document);
		deleteFileWhenTransactionEnds(document.getStoragePath(), TransactionSynchronization.STATUS_COMMITTED);
	}

	/** Files are not transactional, so a file whose row was never committed is removed again. */
	private StoredFile store(Long workspaceId, MultipartFile file) {
		try {
			StoredFile stored = documentStorage.store(workspaceId, file.getInputStream());
			deleteFileWhenTransactionEnds(stored.path(), TransactionSynchronization.STATUS_ROLLED_BACK);
			return stored;
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not store the document", exception);
		}
	}

	private void deleteFileWhenTransactionEnds(String path, int requiredStatus) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status != requiredStatus) {
					return;
				}
				try {
					documentStorage.delete(path);
				} catch (IOException exception) {
					log.warn("Could not delete the stored file {}", path, exception);
				}
			}
		});
	}

	private Document find(Long documentId) {
		return documentRepository.findById(documentId)
				.orElseThrow(() -> new ResourceNotFoundException("Document"));
	}

	private WorkspaceMember requireRole(Long userId, Document document, WorkspaceRole minimum) {
		return workspaceAccessService.requireRole(userId, document.getWorkspace().getId(), minimum, "Document");
	}

	private Party findUploader(Long workspaceId, Long partyId) {
		if (partyId == null) {
			return null;
		}
		return partyRepository.findById(partyId)
				.filter(party -> party.getWorkspace().getId().equals(workspaceId))
				.orElseThrow(() -> new InvalidRequestException("The uploading party is not in this workspace"));
	}

	private static String filenameOf(MultipartFile file) {
		String filename = StringUtils.getFilename(StringUtils.cleanPath(
				file.getOriginalFilename() == null ? "" : file.getOriginalFilename()));
		return StringUtils.hasText(filename) ? truncate(filename, MAX_FILENAME_LENGTH) : "document";
	}

	private static String contentTypeOf(MultipartFile file) {
		try {
			String contentType = file.getContentType();
			if (StringUtils.hasText(contentType) && contentType.length() <= MAX_CONTENT_TYPE_LENGTH) {
				return MediaType.parseMediaType(contentType).toString();
			}
		} catch (InvalidMediaTypeException exception) {
			log.debug("Ignoring invalid content type {}", file.getContentType());
		}
		return MediaType.APPLICATION_OCTET_STREAM_VALUE;
	}

	private static String truncate(String text, int maxLength) {
		return text.length() <= maxLength ? text : text.substring(0, maxLength);
	}

}
