package com.example.resumeRagProfileMatching.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "resume")
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ResumeDocument {
    @Id
    private String id;        // Unique identifier (e.g., UUID)
    private String content;   // The raw text or chunked text
    private String fileName;  // Original filename for UI display
    private String filePath;  // Absolute path for re-processing if needed
    private Long fileSize;     //fileSyze in bytes
    private LocalDateTime processedAt; //processing time

}
