package com.example.resumeRagProfileMatching.service;

import com.example.resumeRagProfileMatching.Entity.ResumeDocument;
import org.springframework.ai.document.Document;

import java.util.List;

public interface IngestionService {
    public List<Document> chunkResume(ResumeDocument resume);

    String ingestAll();
}
