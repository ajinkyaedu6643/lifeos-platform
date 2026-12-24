package com.lifeos.service;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.lifeos.dto.CreateDocumentRequest;
import com.lifeos.dto.DocumentResponse;
import com.lifeos.dto.UpdateDocumentRequest;

public interface DocumentService {

	DocumentResponse uploadDocument(Long userId, CreateDocumentRequest request, MultipartFile file);

	/** Every filter is optional. Without a workspace, searches all of the user's workspaces. */
	Page<DocumentResponse> searchDocuments(Long userId, Long workspaceId, Long tagId, String query,
			Pageable pageable);

	DocumentResponse getDocument(Long userId, Long documentId);

	DocumentContent getContent(Long userId, Long documentId);

	DocumentResponse updateDocument(Long userId, Long documentId, UpdateDocumentRequest request);

	void deleteDocument(Long userId, Long documentId);

	record DocumentContent(DocumentResponse document, Resource content) {
	}

}
