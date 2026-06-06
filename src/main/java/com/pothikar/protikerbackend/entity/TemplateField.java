package com.pothikar.protikerbackend.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.pothikar.protikerbackend.enums.FieldType;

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

    @Column(name = "display_order", nullable = false)
    private short displayOrder = 0;
}