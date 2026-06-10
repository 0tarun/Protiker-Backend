package com.pothikar.protikerbackend.dto.library;

public class SubmitArticleRequest {

    private String categorySlug;
    private String titleBn;
    private String difficulty;
    private Integer readTimeMins;
    private String tags;
    private String lawsCited;
    private String sections;
    private String relatedSlugs;

    public SubmitArticleRequest() {
    }

    // Getters and Setters
    public String getCategorySlug() {
        return categorySlug;
    }

    public void setCategorySlug(String categorySlug) {
        this.categorySlug = categorySlug;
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

    public String getSections() {
        return sections;
    }

    public void setSections(String sections) {
        this.sections = sections;
    }

    public String getRelatedSlugs() {
        return relatedSlugs;
    }

    public void setRelatedSlugs(String relatedSlugs) {
        this.relatedSlugs = relatedSlugs;
    }
}
