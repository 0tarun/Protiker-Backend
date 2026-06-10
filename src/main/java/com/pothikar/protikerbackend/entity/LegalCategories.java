package com.pothikar.protikerbackend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "legalCategories")
public class LegalCategories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Short id;

    @Column(length = 80, nullable = false, unique = true)
    private String slug;

    @Column(name = "name_bn", length = 120, nullable = false)
    private String nameBn;

    @Column(name = "name_en", length = 120, nullable = false)
    private String nameEn;

    @Column(name = "icon_key", length = 60)
    private String iconKey;

    @Column(name = "display_order", nullable = false)
    private Short displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    // ── Rights Library fields ──

    @Column(length = 10)
    private String color;

    @Column(name = "light_color", length = 10)
    private String lightColor;

    @Column(name = "dark_color", length = 10)
    private String darkColor;

    @Column(name = "law_bn", length = 200)
    private String lawBn;

    @Column(name = "description_bn", length = 300)
    private String descriptionBn;

    @Column(name = "sub_tags", columnDefinition = "TEXT")
    private String subTags;

    @Column(name = "article_count")
    private Integer articleCount;

    public LegalCategories() {
    }

    // ── Getters & Setters ──

    public short getId() {
        return id;
    }

    public void setId(short id) {
        this.id = id;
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

    public String getIconKey() {
        return iconKey;
    }

    public void setIconKey(String iconKey) {
        this.iconKey = iconKey;
    }

    public Short getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Short displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getLightColor() {
        return lightColor;
    }

    public void setLightColor(String lightColor) {
        this.lightColor = lightColor;
    }

    public String getDarkColor() {
        return darkColor;
    }

    public void setDarkColor(String darkColor) {
        this.darkColor = darkColor;
    }

    public String getLawBn() {
        return lawBn;
    }

    public void setLawBn(String lawBn) {
        this.lawBn = lawBn;
    }

    public String getDescriptionBn() {
        return descriptionBn;
    }

    public void setDescriptionBn(String descriptionBn) {
        this.descriptionBn = descriptionBn;
    }

    public String getSubTags() {
        return subTags;
    }

    public void setSubTags(String subTags) {
        this.subTags = subTags;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }
}
