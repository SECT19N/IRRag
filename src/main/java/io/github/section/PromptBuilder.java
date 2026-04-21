package io.github.section;

import io.github.section.records.Document;

import java.util.List;

public class PromptBuilder {
    public String buildRagPrompt(List<Document> retrievedDocs, String question) {
        StringBuilder sb = new StringBuilder();

        sb.append("You are a knowledgeable assistant. Answer the user's question using the following approach:\n\n");
        sb.append("1. For any product, topic, or detail that appears in the provided documents, use ONLY the document information — do not contradict or supplement it with outside knowledge.\n");
        sb.append("2. For anything NOT covered by the documents (such as comparison products, general context, or background knowledge), use your own training knowledge freely.\n");
        sb.append("3. Clearly distinguish when you are drawing from the documents vs. your own knowledge.\n\n");

        for (int i = 0; i < retrievedDocs.size(); i++) {
            Document doc = retrievedDocs.get(i);

            sb.append("--- DOCUMENT ").append(i + 1).append(" ---\n");
            sb.append(doc.content()).append("\n\n");
        }

        sb.append("--- QUESTION ---\n");
        sb.append(question).append("\n\n");
        sb.append("Answer based only on the documents above:");

        return sb.toString();
    }
}
