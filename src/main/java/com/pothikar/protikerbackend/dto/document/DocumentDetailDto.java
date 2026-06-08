package com.pothikar.protikerbackend.dto.document;

import java.util.Map;

public class DocumentDetailDto extends DocumentSummaryDto {

    private String legalBasis;
    private String addressedTo;
    private String generatedContent;
    private Map<String, String> fieldValues;
    private Map<String, Object> submissionGuide;

    public String getLegalBasis() {
        return legalBasis;
    }

    public void setLegalBasis(String legalBasis) {
        this.legalBasis = legalBasis;
    }

    public String getAddressedTo() {
        return addressedTo;
    }

    public void setAddressedTo(String addressedTo) {
        this.addressedTo = addressedTo;
    }

    public String getGeneratedContent() {
        return generatedContent;
    }

    public void setGeneratedContent(String generatedContent) {
        this.generatedContent = generatedContent;
    }

    public Map<String, String> getFieldValues() {
        return fieldValues;
    }

    public void setFieldValues(Map<String, String> fieldValues) {
        this.fieldValues = fieldValues;
    }

    public Map<String, Object> getSubmissionGuide() {
        return submissionGuide;
    }

    public void setSubmissionGuide(Map<String, Object> submissionGuide) {
        this.submissionGuide = submissionGuide;
    }
}
