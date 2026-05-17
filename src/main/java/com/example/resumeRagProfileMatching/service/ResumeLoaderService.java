package com.example.resumeRagProfileMatching.service;

import com.example.resumeRagProfileMatching.Entity.ResumeDocument;

import java.util.List;

public interface ResumeLoaderService {

    public List<ResumeDocument> loadAllResume();
    public ResumeDocument loadResume(String fileName);
}
