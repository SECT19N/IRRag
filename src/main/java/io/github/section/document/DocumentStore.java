package io.github.section.document;

import io.github.section.records.Document;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DocumentStore {
    private final List<Document> documents = new ArrayList<>();

    public void loadFromResources(String resourceDir) {
        try {
            Path path = Paths.get(getClass().getResource(resourceDir).toURI());

            try (DirectoryStream<Path> stream = Files.newDirectoryStream(path, "*.txt")) {
                for (Path file : stream) {
                    String content = Files.readString(file);
                    String id = file.getFileName().toString().replace(".txt", "");
                    String title = id.replace('_', ' ').toUpperCase();

                    documents.add(new Document(id, title, content));
                }
            }
        } catch (Exception e) {
            System.out.println("Error while loading " + resourceDir + ": " + e.getMessage());;
        }
    }

    public List<Document> getAll() {
        return Collections.unmodifiableList(documents);
    }
}
