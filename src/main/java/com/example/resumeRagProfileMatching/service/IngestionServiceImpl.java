package com.example.resumeRagProfileMatching.service;

import com.example.resumeRagProfileMatching.Entity.ResumeDocument;
import com.example.resumeRagProfileMatching.repository.ResumeDocumentRepository;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class IngestionServiceImpl implements IngestionService {

    private final VectorStore vectorStore;
    private final ResumeLoaderService resumeLoaderService;
    private final ResumeDocumentRepository resumeDocumentRepository;

    public IngestionServiceImpl(VectorStore vectorStore,
                                ResumeLoaderService resumeLoaderService,
                                ResumeDocumentRepository resumeDocumentRepository) {
        this.vectorStore = vectorStore;
        this.resumeLoaderService = resumeLoaderService;
        this.resumeDocumentRepository = resumeDocumentRepository;
    }

    @Override
    public List<Document> chunkResume(ResumeDocument resume) {
        TokenTextSplitter splitter =  TokenTextSplitter.builder()
                .withChunkSize(800)           // Good balance for resume context
                .withKeepSeparator(true)      // Keeps formatting intact
                .withMinChunkSizeChars(100)   // Filters out headers/footers
                .build();

        Map<String,Object> metaData = Map.of(
                "file_name", resume.getFileName(),
                "file_path", resume.getFilePath()
        );
        Document resumeDoc = new Document(resume.getContent(),metaData);
        return splitter.apply(List.of(resumeDoc));
    }

    @Override
    public String ingestAll() {
        List<ResumeDocument> resumes = resumeLoaderService.loadAllResume();

        Set<String> previouslyIngested = resumeDocumentRepository.findAll().stream()
                .map(ResumeDocument::getFileName)
                .collect(Collectors.toSet());

        List<ResumeDocument> newResumes = resumes.stream()
                .filter(resume -> !previouslyIngested.contains(resume.getFileName()))
                .toList();

        if (newResumes.isEmpty()) {
            return "No new resumes found to ingest.";
        }

        List<ResumeDocument> persisted = newResumes.stream()
                .map(resume -> {
                    resume.setId(UUID.randomUUID().toString());
                    return resumeDocumentRepository.save(resume);
                })
                .toList();

        List<Document> allChunks = persisted.stream()
                .flatMap(resume -> chunkResume(resume).stream())
                .toList();

        vectorStore.accept(allChunks);
        return "Successfully ingested " + persisted.size() + " new resumes (" + allChunks.size() + " chunks).";
    }

}