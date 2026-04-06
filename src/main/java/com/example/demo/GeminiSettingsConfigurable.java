package com.example.demo;

import com.intellij.openapi.options.Configurable;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPasswordField;
import com.intellij.ui.components.JBTextArea;
import com.intellij.util.ui.FormBuilder;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.util.Arrays;

public class GeminiSettingsConfigurable implements Configurable {

    private final GeminiSettingsState settingsState = GeminiSettingsState.getInstance();
    private final JBPasswordField apiKeyField = new JBPasswordField();
    private final JBTextArea qualityRulesField = new JBTextArea(10, 80);
    private final JPanel mainPanel;

    public GeminiSettingsConfigurable() {
        mainPanel = FormBuilder.createFormBuilder()
                .addLabeledComponent(new JBLabel("Gemini API Key:"), apiKeyField, 1, false)
                .addLabeledComponent(new JBLabel("Quality Rules:"), qualityRulesField, 5, true)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
    }

    @Override
    public String getDisplayName() {
        return "Gemini Code Check";
    }

    @Override
    public JComponent createComponent() {
        return mainPanel;
    }

    @Override
    public boolean isModified() {
        return !new String(apiKeyField.getPassword()).equals(settingsState.getApiKey()) ||
                !qualityRulesField.getText().equals(settingsState.getQualityRules());
    }

    @Override
    public void apply() {
        settingsState.setApiKey(new String(apiKeyField.getPassword()));
        settingsState.setQualityRules(qualityRulesField.getText());
    }

    @Override
    public void reset() {
        apiKeyField.setText(settingsState.getApiKey());
        qualityRulesField.setText(settingsState.getQualityRules());
    }
}
