package org.example.marknote.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Folder {
    private final Path rootPath;
    private final Set<Path> noteFiles;

    public Folder() {
        String userHome = System.getProperty("user.home");
        this.rootPath = Paths.get(userHome, "Documents", "MarkNote");
        this.noteFiles = new HashSet<>();
        initialize();
    }

    private void initialize() {
        if (!Files.exists(rootPath)) {
            try {
                Files.createDirectories(rootPath);
            } catch (IOException e) {
                e.printStackTrace(); // In a real app, handle this better
            }
        }
        refreshNoteFiles();
    }

    public void refreshNoteFiles() {
        noteFiles.clear();
        if (Files.exists(rootPath)) {
            try (Stream<Path> stream = Files.list(rootPath)) {
                Set<Path> files = stream
                        .filter(file -> !Files.isDirectory(file))
                        .filter(file -> file.toString().toLowerCase().endsWith(".md"))
                        .collect(Collectors.toSet());
                noteFiles.addAll(files);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public Path getRootPath() {
        return rootPath;
    }

    public Set<Path> getNoteFiles() {
        return noteFiles;
    }
    
    public void addNoteFile(Path path) {
        noteFiles.add(path);
    }
}
