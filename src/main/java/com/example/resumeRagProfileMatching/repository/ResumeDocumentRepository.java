package com.example.resumeRagProfileMatching.repository;

import com.example.resumeRagProfileMatching.Entity.ResumeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeDocumentRepository extends JpaRepository<ResumeDocument,String> {
}
