package com.lifeos.controller;

import java.nio.charset.StandardCharsets;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.lifeos.dto.CreateDocumentRequest;
import com.lifeos.dto.DocumentResponse;
import com.lifeos.dto.UpdateDocumentRequest;
import com.lifeos.security.AuthenticatedUser;
import com.lifeos.service.DocumentService;
import com.lifeos.service.DocumentService.DocumentContent;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

	private final DocumentService documentService;

	public DocumentController(DocumentService documentService) {
		this.documentService = documentService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public DocumentResponse uploadDocument(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @ModelAttribute CreateDocumentRequest request, @RequestPart MultipartFile file) {
		return documentService.uploadDocument(user.getId(), request, file);
	}

	@GetMapping
	public Page<DocumentResponse> searchDocuments(@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam(required = false) Long workspaceId,
			@RequestParam(required = false) Long tagId,
			@RequestParam(name = "q", required = false) String query,
			@ParameterObject Pageable pageable) {
		return documentService.searchDocuments(user.getId(), workspaceId, tagId, query, pageable);
	}

	@GetMapping("/{documentId}")
	public DocumentResponse getDocument(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long documentId) {
		return documentService.getDocument(user.getId(), documentId);
	}

	/** Always an attachment, so an uploaded HTML file can never run as a page of this site. */
	@GetMapping("/{documentId}/content")
	public ResponseEntity<Resource> downloadDocument(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long documentId) {
		DocumentContent download = documentService.getContent(user.getId(), documentId);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(download.document().contentType()))
				.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
						.filename(download.document().originalFilename(), StandardCharsets.UTF_8)
						.build().toString())
				.body(download.content());
	}

	@PutMapping("/{documentId}")
	public DocumentResponse updateDocument(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long documentId, @Valid @RequestBody UpdateDocumentRequest request) {
		return documentService.updateDocument(user.getId(), documentId, request);
	}

	@DeleteMapping("/{documentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteDocument(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long documentId) {
		documentService.deleteDocument(user.getId(), documentId);
	}

}
