package io.github.section.retrieval;

import io.github.section.records.Document;
import io.github.section.records.ScoreDoc;

import java.util.*;

public class SimpleRetriever {
    private static final Set<String> STOPWORDS = Set.of(
            "what", "is", "the", "are", "a", "an", "and", "or", "of", "in",
            "to", "for", "how", "does", "do", "it", "its", "this", "that",
            "with", "has", "have", "new", "standard", "via", "fits", "up"
    );

    public List<Document> retrieve(List<Document> docs, String query, int topK) {
        String[] queryTerms = tokenize(query);

        return docs.stream()
                .map(doc -> new ScoreDoc(doc, score(doc, queryTerms)))
                .filter(sd -> sd.score() > 0)
                .sorted(Comparator.comparingDouble(ScoreDoc::score).reversed())
                .limit(topK)
                .map(ScoreDoc::doc)
                .toList();
    }

    private double score(Document doc, String[] queryTerms) {
        String[] docTokens = tokenize(doc.title() + " " + doc.content());
        int totalTokens = docTokens.length;
        if (totalTokens == 0) return 0;

        Map<String, Integer> tf = new HashMap<>();
        for (String t : docTokens) tf.merge(t, 1, Integer::sum);

        double score = 0;
        for (String term : queryTerms) {
            if (STOPWORDS.contains(term)) continue;

            double normalizedTf = tf.getOrDefault(term, 0) / (double) totalTokens;
            score += normalizedTf;

            if (doc.title().toLowerCase().contains(term)) {
                score += 0.5;
            }
        }
        return score;
    }

    public String[] tokenize(String text) {
        return Arrays.stream(
                text.toLowerCase()
                        .replaceAll("[^a-zA-Z0-9\\s+]", "")
                        .split("\\s+")
        ).filter(t -> !t.isBlank()).toArray(String[]::new);
    }
}
