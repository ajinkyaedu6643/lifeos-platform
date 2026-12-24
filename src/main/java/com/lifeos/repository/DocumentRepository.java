package com.lifeos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.lifeos.entity.Document;
import com.lifeos.entity.Party;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long>, JpaSpecificationExecutor<Document> {

	@Modifying(flushAutomatically = true)
	@Query("update Document d set d.uploadedBy = null where d.uploadedBy = :party")
	void clearUploadedBy(Party party);

}
