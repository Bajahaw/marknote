package org.example.marknote.controller;

import org.example.marknote.model.Folder;
import org.example.marknote.model.Note;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NoteController {
    private final Folder folder;

    public NoteController() {
        this.folder = new Folder();
    }

    public Note createNewNote() {
        return new Note("", null);
    }

    public void saveNote(Note note) throws IOException {
        String title = note.getTitle();
        if (title == null || title.isEmpty()) {
            title = "Untitled";
        }
        
        // Sanitize filename
        String fileName = title.replaceAll("[^a-zA-Z0-9.\\-]", "_") + ".md";
        Path newFilePath = folder.getRootPath().resolve(fileName);
        
        // Handle rename: if we have an existing file path and it's different from the new one
        if (note.getFilePath() != null && !note.getFilePath().equals(newFilePath)) {
             if (Files.exists(note.getFilePath())) {
                 try {
                    Files.delete(note.getFilePath());
                    folder.getNoteFiles().remove(note.getFilePath());
                 } catch (IOException e) {
                     e.printStackTrace();
                 }
             }
        }

        Files.writeString(newFilePath, note.getMarkdown());
        note.setFilePath(newFilePath);
        note.setModified(LocalDateTime.now());
        note.setModified(false);
        
        folder.addNoteFile(newFilePath);
    }

    public List<Note> searchNotes(String keyword) {
        folder.refreshNoteFiles();
        List<Note> results = new ArrayList<>();
        for (Path path : folder.getNoteFiles()) {
            try {
                String content = Files.readString(path);
                // Simple case-insensitive search in content or filename
                if (keyword == null || keyword.isEmpty() || 
                    content.toLowerCase().contains(keyword.toLowerCase()) || 
                    path.getFileName().toString().toLowerCase().contains(keyword.toLowerCase())) {
                    
                    BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                    LocalDateTime created = LocalDateTime.ofInstant(attrs.creationTime().toInstant(), ZoneId.systemDefault());
                    LocalDateTime modified = LocalDateTime.ofInstant(attrs.lastModifiedTime().toInstant(), ZoneId.systemDefault());
                    
                    Note note = new Note(UUID.randomUUID().toString(), content, path, created, modified);
                    results.add(note);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return results;
    }
}
