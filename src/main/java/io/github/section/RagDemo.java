package io.github.section;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.section.document.DocumentStore;
import io.github.section.records.Document;
import io.github.section.retrieval.SimpleRetriever;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class RagDemo {
    public static void main(String[] args) throws IOException {
        Dotenv dotenv = Dotenv.load();
        String apiKey = dotenv.get("GeminiApiKey");
        GeminiClient gemini = new GeminiClient(apiKey);

        DocumentStore store = new DocumentStore();
        store.loadFromResources("/documents");

        int docCount = store.getAll().size();
        if (docCount == 0) {
            System.err.println("[ERROR] No documents loaded. Check your /resources/documents folder.");
            return;
        }

        SimpleRetriever retriever = new SimpleRetriever();
        PromptBuilder promptBuilder = new PromptBuilder();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=".repeat(70));
        System.out.println("  RAG DEMO  —  " + docCount + " document(s) loaded");
        System.out.println("  Commands: 'compare' = show raw vs RAG  |  'docs' = list loaded docs  |  'exit'");
        System.out.println("=".repeat(70));

        while (true) {
            System.out.print("\nYou: ");
            String input = scanner.nextLine().trim();

            if (input.isBlank()) continue;

            switch (input.toLowerCase()) {
                case "exit", "quit" -> {
                    System.out.println("Bye.");
                    return;
                }
                case "docs" -> {
                    System.out.println("\nLoaded documents:");
                    store.getAll().forEach(d -> System.out.println("  • " + d.title() + " [" + d.id() + "]"));
                    continue;
                }
                case "compare" -> {
                    System.out.print("Question to compare: ");
                    String question = scanner.nextLine().trim();
                    if (question.isBlank()) continue;

                    System.out.println("\n>>> WITHOUT RAG:");
                    System.out.println(gemini.generate(question));

                    List<Document> retrieved = retriever.retrieve(store.getAll(), question, 5);
                    System.out.println("\n>>> RETRIEVED DOCS:");
                    retrieved.forEach(d -> System.out.println("  • " + d.title()));

                    System.out.println("\n>>> WITH RAG:");
                    System.out.println(gemini.generate(promptBuilder.buildRagPrompt(retrieved, question)));
                    continue;
                }
            }

            // Normal RAG query
            List<Document> retrieved = retriever.retrieve(store.getAll(), input, 2);

            System.out.println("\n[Retrieved: " +
                    retrieved.stream().map(Document::title).reduce((a, b) -> a + ", " + b).orElse("none")
                    + "]");

            String response = gemini.generate(promptBuilder.buildRagPrompt(retrieved, input));
            System.out.println("\nAssistant: " + response);
        }
    }
}