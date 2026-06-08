package com.pothikar.protikerbackend.entity;

import com.pothikar.protikerbackend.enums.FieldType;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "template_fields")
public class TemplateField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private DocumentTemplate template;

    @Column(name = "field_key", length = 80, nullable = false)
    private String fieldKey;

    @Column(name = "label_bn", length = 150, nullable = false)
    private String labelBn;

    @Column(name = "label_en", length = 150, nullable = false)
    private String labelEn;

    @Column(name = "placeholder_bn", length = 200)
    private String placeholderBn;

    @Column(name = "hint_bn", length = 300)
    private String hintBn;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false)
    private FieldType fieldType = FieldType.TEXT;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "select_options", columnDefinition = "json")
    private String selectOptions;

    @Column(name = "is_required", nullable = false)
    private boolean isRequired = true;

    @Column(name = "can_prefill_from_chat", nullable = false)
    private boolean canPrefillFromChat = false;

    @Column(name = "step", nullable = false)
    private short step = 1;

    @Column(name = "display_order", nullable = false)
    private short displayOrder = 0;

    public TemplateField() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DocumentTemplate getTemplate() {
        return template;
    }

    public void setTemplate(DocumentTemplate template) {
        this.template = template;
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

    public FieldType getFieldType() {
        return fieldType;
    }

    public void setFieldType(FieldType fieldType) {
        this.fieldType = fieldType;
    }

    public String getSelectOptions() {
        return selectOptions;
    }

    public void setSelectOptions(String selectOptions) {
        this.selectOptions = selectOptions;
    }

    public boolean isRequired() {
        return isRequired;
    }

    public void setRequired(boolean required) {
        isRequired = required;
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
