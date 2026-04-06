package com.example.demo;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.ServiceManager;

@Service
public final class GeminiSettingsState {

    public static GeminiSettingsState getInstance() {
        return ServiceManager.getService(GeminiSettingsState.class);
    }

    private static final String SERVICE_NAME = "GeminiCodeCheck";
    private static final String API_KEY_NAME = "GEMINI_API_KEY";
    private static final String QUALITY_RULES_KEY = "GEMINI_QUALITY_RULES";

    private static final String DEFAULT_QUALITY_RULES =
            "1. No magic numbers.\n" +
            "2. Functions should be short and do one thing.\n" +
            "3. Avoid deeply nested loops or conditionals.\n" +
            "4. Variable names should be descriptive.";

    private final CredentialAttributes credentialAttributes = new CredentialAttributes(SERVICE_NAME, API_KEY_NAME);
    private final PropertiesComponent properties = PropertiesComponent.getInstance();

    public String getApiKey() {
        String password = PasswordSafe.getInstance().getPassword(credentialAttributes);
        return password != null ? password : "";
    }

    public void setApiKey(String value) {
        Credentials credentials = new Credentials(API_KEY_NAME, value);
        PasswordSafe.getInstance().set(credentialAttributes, credentials);
    }

    public String getQualityRules() {
        return properties.getValue(QUALITY_RULES_KEY, DEFAULT_QUALITY_RULES);
    }

    public void setQualityRules(String value) {
        properties.setValue(QUALITY_RULES_KEY, value);
    }
}
