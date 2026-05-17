package com.example.resumeRagProfileMatching.service;

import com.example.resumeRagProfileMatching.Entity.ResumeDocument;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class IngestionServiceImpl implements IngestionService{

    private final VectorStore vectorStore;
    @Autowired
    private ResumeLoaderService resumeLoaderService;

    public IngestionServiceImpl(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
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
        // 2. Chunk them and flatten into a single List<Document>
        List<Document> allChunks = resumes.stream()
                .flatMap(resume -> chunkResume(resume).stream())
                .toList();

        // 3. Save to Vector Store
        if (!allChunks.isEmpty()) {
            vectorStore.accept(allChunks);
            return "Successfully Ingested " + allChunks.size() + " chunks.";
        }

        return "No documents found to ingest.";
    }


}
