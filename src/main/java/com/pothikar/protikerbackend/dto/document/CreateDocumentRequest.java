package com.pothikar.protikerbackend.dto.document;

import java.util.Map;

public class CreateDocumentRequest {

    private String templateSlug;
    private String language = "bn";
    private String generationMethod = "standalone";
    private Long chatSessionId;
    private Map<String, String> fieldValues;
    private boolean saveAsDraft = false;

    public String getTemplateSlug() {
        return templateSlug;
    }

    public void setTemplateSlug(String templateSlug) {
        this.templateSlug = templateSlug;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getGenerationMethod() {
        return generationMethod;
    }

    public void setGenerationMethod(String generationMethod) {
        this.generationMethod = generationMethod;
    }

    public Long getChatSessionId() {
        return chatSessionId;
    }

    public void setChatSessionId(Long chatSessionId) {
        this.chatSessionId = chatSessionId;
    }

    public Map<String, String> getFieldValues() {
        return fieldValues;
    }

    public void setFieldValues(Map<String, String> fieldValues) {
        this.fieldValues = fieldValues;
    }

    public boolean isSaveAsDraft() {
        return saveAsDraft;
    }

    public void setSaveAsDraft(boolean saveAsDraft) {
        this.saveAsDraft = saveAsDraft;
    }
}
