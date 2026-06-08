package com.pothikar.protikerbackend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_templates")
public class DocumentTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Short id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private LegalCategories category;

    @Column(length = 100, nullable = false, unique = true)
    private String slug;

    @Column(name = "name_bn", length = 200, nullable = false)
    private String nameBn;

    @Column(name = "name_en", length = 200, nullable = false)
    private String nameEn;

    @Column(name = "description_bn", columnDefinition = "TEXT")
    private String descriptionBn;

    @Column(name = "description_en", columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "addressed_to", length = 100)
    private String addressedTo;

    @Column(name = "legal_basis")
    private String legalBasis;

    @Column(name = "supports_bn", nullable = false)
    private boolean supportsBn = true;

    @Column(name = "supports_en", nullable = false)
    private boolean supportsEn = true;

    @Column(name = "is_mvp", nullable = false)
    private boolean isMvp = false;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "display_order", nullable = false)
    private short displayOrder = 0;

    @Column(name = "icon_bg", length = 20)
    private String iconBg;

    @Column(name = "icon_color", length = 20)
    private String iconColor;

    @JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(name = "submission_guide", columnDefinition = "json")
    private String submissionGuide;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public DocumentTemplate(){

    }

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
    }

    public LegalCategories getCategory() {
        return category;
    }

    public void setCategory(LegalCategories category) {
        this.category = category;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getNameBn() {
        return nameBn;
    }

    public void setNameBn(String nameBn) {
        this.nameBn = nameBn;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getDescriptionBn() {
        return descriptionBn;
    }

    public void setDescriptionBn(String descriptionBn) {
        this.descriptionBn = descriptionBn;
    }

    public String getDescriptionEn() {
        return descriptionEn;
    }

    public void setDescriptionEn(String descriptionEn) {
        this.descriptionEn = descriptionEn;
    }

    public String getAddressedTo() {
        return addressedTo;
    }

    public void setAddressedTo(String addressedTo) {
        this.addressedTo = addressedTo;
    }

    public String getLegalBasis() {
        return legalBasis;
    }

    public void setLegalBasis(String legalBasis) {
        this.legalBasis = legalBasis;
    }

    public boolean isSupportsBn() {
        return supportsBn;
    }

    public void setSupportsBn(boolean supportsBn) {
        this.supportsBn = supportsBn;
    }

    public boolean isSupportsEn() {
        return supportsEn;
    }

    public void setSupportsEn(boolean supportsEn) {
        this.supportsEn = supportsEn;
    }

    public boolean isMvp() {
        return isMvp;
    }

    public void setMvp(boolean mvp) {
        isMvp = mvp;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public short getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(short displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getIconBg() {
        return iconBg;
    }

    public void setIconBg(String iconBg) {
        this.iconBg = iconBg;
    }

    public String getIconColor() {
        return iconColor;
    }

    public void setIconColor(String iconColor) {
        this.iconColor = iconColor;
    }

    public String getSubmissionGuide() {
        return submissionGuide;
    }

    public void setSubmissionGuide(String submissionGuide) {
        this.submissionGuide = submissionGuide;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}