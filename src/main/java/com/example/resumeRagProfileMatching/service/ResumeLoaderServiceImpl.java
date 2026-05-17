package com.example.resumeRagProfileMatching.service;

import com.example.resumeRagProfileMatching.Entity.ResumeDocument;
import com.example.resumeRagProfileMatching.Exception.LoadingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

@Service
public class ResumeLoaderServiceImpl implements ResumeLoaderService{

    private final Logger log = LoggerFactory.getLogger(ResumeLoaderServiceImpl.class);

    @Value("${app.resume.directory}")
    private String resumeDir;


    @Override
    public List<ResumeDocument> loadAllResume() {
        Path dir = Paths.get(resumeDir);
        List<ResumeDocument> resumes;
        try(Stream<Path> files = Files.walk(dir)){
            resumes = files.filter(p -> p.toString().endsWith(".pdf")).
                    map(this::parsePdf)
                    .toList();
        } catch (IOException e) {
            throw new LoadingException();
        }
        return resumes;
    }

    @Override
    public ResumeDocument loadResume(String fileName) {
        ResumeDocument resume = null;
        Path filePath = Paths.get(resumeDir, fileName);
        if (Files.exists(filePath)){
            resume = parsePdf(filePath);
        }
        return resume;
    }

        private ResumeDocument parsePdf(Path path){
        log.info("path {}",path);
        ResumeDocument resumeDocument = new ResumeDocument();
        try (PDDocument doc = Loader.loadPDF(path.toFile())){
            log.info("PDDocument : {}",doc);
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(doc);

            resumeDocument.setFileName(path.getFileName().toString());
            resumeDocument.setFilePath(path.toAbsolutePath().toString());
            resumeDocument.setContent(text);
            resumeDocument.setFileSize(Files.size(path)); // Get file size in bytes
            resumeDocument.setProcessedAt(LocalDateTime.now());

            log.info("parsed resume document :{}",resumeDocument);
        } catch (IOException e) {
            throw new LoadingException("Exception while parsing pdf");
        }
        return resumeDocument;
    }
}
