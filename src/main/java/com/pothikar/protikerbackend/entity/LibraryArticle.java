package com.pothikar.protikerbackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "library_articles", indexes = {
        @Index(name = "idx_lib_art_category", columnList = "category_slug"),
        @Index(name = "idx_lib_art_slug", columnList = "slug")
})
public class LibraryArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_slug", nullable = false, length = 80)
    private String categorySlug;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "title_bn", nullable = false, length = 300)
    private String titleBn;

    @Column(length = 20)
    private String difficulty;

    @Column(name = "read_time_mins")
    private Integer readTimeMins;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @Column(name = "avg_rating")
    private Double avgRating = 0.0;

    @Column(name = "helpful_count", nullable = false)
    private Integer helpfulCount = 0;

    @Column(name = "not_helpful_count", nullable = false)
    private Integer notHelpfulCount = 0;

    @Column(name = "published_at")
    private LocalDate publishedAt;

    @Column(columnDefinition = "TEXT")
    private String tags;

    @Column(name = "laws_cited", columnDefinition = "TEXT")
    private String lawsCited;

    @Column(name = "related_slugs", columnDefinition = "TEXT")
    private String relatedSlugs;

    @Column(columnDefinition = "LONGTEXT")
    private String sections;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "APPROVED";

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LibraryArticle() {
    }

    // ── Getters & Setters ──

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategorySlug() {
        return categorySlug;
    }

    public void setCategorySlug(String categorySlug) {
        this.categorySlug = categorySlug;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitleBn() {
        return titleBn;
    }

    public void setTitleBn(String titleBn) {
        this.titleBn = titleBn;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getReadTimeMins() {
        return readTimeMins;
    }

    public void setReadTimeMins(Integer readTimeMins) {
        this.readTimeMins = readTimeMins;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(Double avgRating) {
        this.avgRating = avgRating;
    }

    public Integer getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Integer getNotHelpfulCount() {
        return notHelpfulCount;
    }

    public void setNotHelpfulCount(Integer notHelpfulCount) {
        this.notHelpfulCount = notHelpfulCount;
    }

    public LocalDate getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDate publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getLawsCited() {
        return lawsCited;
    }

    public void setLawsCited(String lawsCited) {
        this.lawsCited = lawsCited;
    }

    public String getRelatedSlugs() {
        return relatedSlugs;
    }

    public void setRelatedSlugs(String relatedSlugs) {
        this.relatedSlugs = relatedSlugs;
    }

    public String getSections() {
        return sections;
    }

    public void setSections(String sections) {
        this.sections = sections;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns true if this is a full article (has sections content).
     * Stub articles have sections = null.
     */
    public boolean isFullArticle() {
        return sections != null && !sections.isBlank();
    }
}
