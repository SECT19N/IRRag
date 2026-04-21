package io.github.section;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

public class GeminiClient {
    private final Client client;
    private final String modelName;

    public GeminiClient(String apiKey) {
        this.client = Client.builder().apiKey(apiKey).build();
        this.modelName = "gemini-3.1-flash-lite-preview";
    }

    public String generate(String prompt) {
        try {
            GenerateContentResponse response = client.models.generateContent(
                    modelName,
                    prompt,
                    null
            );

            return response.text();
        } catch (Exception ex) {
            return "Exception: " + ex.getMessage();
        }
    }
}
