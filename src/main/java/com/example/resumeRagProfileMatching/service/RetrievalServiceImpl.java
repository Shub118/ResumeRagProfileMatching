package com.example.resumeRagProfileMatching.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RetrievalServiceImpl implements RetrievalService{

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RetrievalServiceImpl(ChatClient.Builder builder, VectorStore vectorStore) {
        // We initialize the ChatClient with a default System Prompt
        this.chatClient = builder
                .defaultSystem("You are an HR Assistant. Answer the question using ONLY the provided resume context.")
                .build();
        this.vectorStore = vectorStore;
    }
    @Override
    public void getRelevantData() {

    }

    public String queryResumes(String userQuery) {
        return chatClient.prompt()
                .user(userQuery)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(SearchRequest.builder()
                                .topK(4) // Target the top 4 matching resume fragments
                                .build())
                        .build())
                .call()
                .content();
    }

}
