package com.example.demo;

import com.google.gson.Gson;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;

public class GeminiAnalyzeCodeAction extends AnAction {

    // Data classes for JSON
    private static class Part {
        String text;
        public Part(String text) { this.text = text; }
    }

    private static class Content {
        List<Part> parts;
        public Content(List<Part> parts) { this.parts = parts; }
    }

    private static class GenerationConfig {
        double temperature;
        public GenerationConfig(double temperature) { this.temperature = temperature; }
    }

    private static class GeminiRequest {
        List<Content> contents;
        GenerationConfig generationConfig;
        public GeminiRequest(List<Content> contents, GenerationConfig generationConfig) {
            this.contents = contents;
            this.generationConfig = generationConfig;
        }
    }

    private static class Candidate {
        Content content;
    }

    private static class GeminiResponse {
        List<Candidate> candidates;
    }

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    @Override
    public void actionPerformed(AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) return;

        Editor editor = e.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
            Messages.showInfoMessage(project, "Please focus on an editor window.", "No Editor Focused");
            return;
        }

        String selectedText = editor.getSelectionModel().getSelectedText();

        if (selectedText == null || selectedText.isBlank()) {
            Messages.showInfoMessage(project, "Пожалуйста, выделите фрагмент кода.", "Нет выделения");
            return;
        }

        String geminiApiKey = System.getenv("GEMINI_API_KEY");
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            Messages.showErrorDialog(project, "GEMINI_API_KEY не установлен в системе.", "Ошибка API");
            return;
        }

        String prompt = "Проанализируй код по 6 правилам:\n" +
                        "1. Надежность тестов, 2. Ассерты, 3. Читаемость, 4. Хардкод, 5. DRY, 6. Архитектура.\n" +
                        "Код:\n" +
                        selectedText;

        GeminiRequest requestBody = new GeminiRequest(
                Collections.singletonList(new Content(Collections.singletonList(new Part(prompt)))),
                new GenerationConfig(0.5)
        );

        String jsonBody = gson.toJson(requestBody);

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + geminiApiKey;

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                String resultText;
                if (response.statusCode() == 200) {
                    GeminiResponse geminiResponse = gson.fromJson(response.body(), GeminiResponse.class);
                    if (geminiResponse != null && geminiResponse.candidates != null && !geminiResponse.candidates.isEmpty()) {
                        Candidate firstCandidate = geminiResponse.candidates.get(0);
                        if (firstCandidate.content != null && firstCandidate.content.parts != null && !firstCandidate.content.parts.isEmpty()) {
                            resultText = firstCandidate.content.parts.get(0).text;
                        } else {
                            resultText = "Пустой ответ от модели.";
                        }
                    } else {
                        resultText = "Пустой ответ от модели.";
                    }
                } else {
                    resultText = "Ошибка API: " + response.statusCode() + "\n" + response.body();
                }

                ApplicationManager.getApplication().invokeLater(() ->
                        Messages.showMessageDialog(project, resultText, "Gemini Analysis", Messages.getInformationIcon())
                );

            } catch (Exception ex) {
                ApplicationManager.getApplication().invokeLater(() ->
                        Messages.showErrorDialog(project, "Ошибка: " + ex.getMessage(), "Критическая ошибка")
                );
            }
        });
    }

    @Override
    public void update(AnActionEvent e) {
        e.getPresentation().setVisible(e.getProject() != null);
        e.getPresentation().setEnabled(true);
    }
}
