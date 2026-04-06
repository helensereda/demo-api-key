package com.example.demo;

import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class GeminiApiClient {

    private static final String QUALITY_RULES =
            "        1. Надежность и стабильность тестов\n" +
            "        2. Ассерты и проверяемость результата\n" +
            "        3. Читаемость и намерение кода\n" +
            "        4. Хардкод и тестовые данные\n" +
            "        5. Повторяемость и DRY\n" +
            "        6. Архитектура тестов";

    private static final String API_URL_TEMPLATE = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=%s";

    // Data classes for JSON
    private static class GeminiRequest {
        List<Content> contents;
        public GeminiRequest(List<Content> contents) { this.contents = contents; }
    }

    private static class Content {
        List<Part> parts;
        public Content(List<Part> parts) { this.parts = parts; }
    }

    private static class Part {
        String text;
        public Part(String text) { this.text = text; }
    }

    private static class GeminiResponse {
        List<Candidate> candidates;
    }

    private static class Candidate {
        Content content;
    }

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    public static String analyzeCode(String code) {
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            return "Ошибка: Переменная окружения GEMINI_API_KEY не установлена. Проверь настройки системы.";
        }

        String prompt =
                "            Ты — эксперт по качеству кода и автоматизации тестирования.\n" +
                "            Проанализируй данный фрагмент кода на соответствие следующим правилам:\n" +
                "            " + QUALITY_RULES + "\n" +
                "            \n" +
                "            Для каждого пункта, где есть нарушения, предложи конкретные исправления.\n" +
                "            Если нарушений нет, кратко похвали автора.\n" +
                "            Пиши на русском языке.\n" +
                "            \n" +
                "            Вот код для анализа:\n" +
                "            ```\n" +
                "            " + code + "\n" +
                "            ```";

        GeminiRequest requestBody = new GeminiRequest(List.of(new Content(List.of(new Part(prompt)))));
        String jsonBody = gson.toJson(requestBody);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(API_URL_TEMPLATE, apiKey)))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                GeminiResponse geminiResponse = gson.fromJson(response.body(), GeminiResponse.class);
                if (geminiResponse != null && geminiResponse.candidates != null && !geminiResponse.candidates.isEmpty()) {
                    Candidate firstCandidate = geminiResponse.candidates.get(0);
                    if (firstCandidate.content != null && firstCandidate.content.parts != null && !firstCandidate.content.parts.isEmpty()) {
                        return firstCandidate.content.parts.get(0).text;
                    }
                }
                return "Ответ от Gemini пуст.";
            } else {
                return "Ошибка от Gemini API: " + response.statusCode() + " " + response.body();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Ошибка при связи с Gemini API: " + e.getMessage();
        }
    }
}
