package com.pothikar.protikerbackend.dto.document;

import java.util.List;
import java.util.Map;

public class TemplateDetailDto extends TemplateSummaryDto {

    private List<TemplateFieldDto> fields;
    private Map<String, Object> submissionGuide;

    public List<TemplateFieldDto> getFields() {
        return fields;
    }

    public void setFields(List<TemplateFieldDto> fields) {
        this.fields = fields;
    }

    public Map<String, Object> getSubmissionGuide() {
        return submissionGuide;
    }

    public void setSubmissionGuide(Map<String, Object> submissionGuide) {
        this.submissionGuide = submissionGuide;
    }
}
