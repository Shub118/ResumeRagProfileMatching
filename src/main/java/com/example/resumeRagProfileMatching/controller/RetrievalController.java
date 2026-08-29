package com.example.resumeRagProfileMatching.controller;

import com.example.resumeRagProfileMatching.service.RetrievalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resume/retrieve")
public class RetrievalController {

    private final RetrievalService retrievalService;

    @Autowired
    public RetrievalController(RetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @GetMapping("/{query}")
    public String queryResumes(@PathVariable String query) {
        return retrievalService.queryResumes(query);
    }

}
