package com.pothikar.protikerbackend.dto.document;

import java.util.List;

public class TemplateFieldDto {

    private Long id;
    private String fieldKey;
    private String labelBn;
    private String labelEn;
    private String placeholderBn;
    private String hintBn;
    private String fieldType;
    private List<String> selectOptions;
    private boolean required;
    private boolean canPrefillFromChat;
    private short step;
    private short displayOrder;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFieldKey() {
        return fieldKey;
    }

    public void setFieldKey(String fieldKey) {
        this.fieldKey = fieldKey;
    }

    public String getLabelBn() {
        return labelBn;
    }

    public void setLabelBn(String labelBn) {
        this.labelBn = labelBn;
    }

    public String getLabelEn() {
        return labelEn;
    }

    public void setLabelEn(String labelEn) {
        this.labelEn = labelEn;
    }

    public String getPlaceholderBn() {
        return placeholderBn;
    }

    public void setPlaceholderBn(String placeholderBn) {
        this.placeholderBn = placeholderBn;
    }

    public String getHintBn() {
        return hintBn;
    }

    public void setHintBn(String hintBn) {
        this.hintBn = hintBn;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) {
        this.fieldType = fieldType;
    }

    public List<String> getSelectOptions() {
        return selectOptions;
    }

    public void setSelectOptions(List<String> selectOptions) {
        this.selectOptions = selectOptions;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public boolean isCanPrefillFromChat() {
        return canPrefillFromChat;
    }

    public void setCanPrefillFromChat(boolean canPrefillFromChat) {
        this.canPrefillFromChat = canPrefillFromChat;
    }

    public short getStep() {
        return step;
    }

    public void setStep(short step) {
        this.step = step;
    }

    public short getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(short displayOrder) {
        this.displayOrder = displayOrder;
    }
}
