package org.example.marknote.model;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

public class Note {
    private final String id;
    private String title;
    private Path filePath;
    private String markdown;
    private LocalDateTime created;
    private LocalDateTime modified;
    private boolean isModified;

    public Note(String markdown, Path filePath) {
        this.id = UUID.randomUUID().toString();
        this.markdown = markdown;
        this.filePath = filePath;
        this.created = LocalDateTime.now();
        this.modified = LocalDateTime.now();
        this.isModified = false;
        updateTitleFromMarkdown();
    }

    // Constructor for loading existing notes
    public Note(String id, String markdown, Path filePath, LocalDateTime created, LocalDateTime modified) {
        this.id = id;
        this.markdown = markdown;
        this.filePath = filePath;
        this.created = created;
        this.modified = modified;
        this.isModified = false;
        updateTitleFromMarkdown();
    }

    public void updateTitleFromMarkdown() {
        if (markdown == null || markdown.isEmpty()) {
            this.title = "Untitled";
            return;
        }
        
        // Find first level-1 heading
        String[] lines = markdown.split("\n");
        for (String line : lines) {
            if (line.trim().startsWith("# ")) {
                this.title = line.trim().substring(2).trim();
                return;
            }
        }
        this.title = "Untitled";
    }

    public String getId() { return id; }
    
    public String getTitle() { return title; }
    
    public Path getFilePath() { return filePath; }
    public void setFilePath(Path filePath) { this.filePath = filePath; }
    
    public String getMarkdown() { return markdown; }
    public void setMarkdown(String markdown) {
        if (!markdown.equals(this.markdown)) {
            this.markdown = markdown;
            this.isModified = true;
            updateTitleFromMarkdown();
        }
    }
    
    public LocalDateTime getCreated() { return created; }
    
    public LocalDateTime getModified() { return modified; }
    public void setModified(LocalDateTime modified) { this.modified = modified; }
    
    public boolean isModified() { return isModified; }
    public void setModified(boolean modified) { isModified = modified; }

    @Override
    public String toString() {
        return title;
    }
}
