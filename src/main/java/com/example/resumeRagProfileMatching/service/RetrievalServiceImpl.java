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
        // Initialize the ChatClient with a system prompt for HR assistant role
        this.chatClient = builder
                .defaultSystem("You are an HR Assistant. Analyze and answer questions using ALL the provided resume profiles. " +
                        "Provide comprehensive analysis based on all relevant profiles found.")
                .build();
        this.vectorStore = vectorStore;
    }

    @Override
    public String queryResumes(String userQuery) {
        // Create SearchRequest WITHOUT topK limit to fetch ALL matching profiles
        // Default behavior is to return all results above similarity threshold
        SearchRequest searchRequest = SearchRequest.builder()
                .query(userQuery)
                .topK(Integer.MAX_VALUE) // Fetch ALL matching profiles without limit
                .build();

        // Use QuestionAnswerAdvisor with builder pattern
        // This will retrieve ALL matching profiles from the vector store
        QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchRequest)
                .build();

        return chatClient.prompt()
                .user(userQuery)
                .advisors(advisor)
                .call()
                .content();
    }

}
