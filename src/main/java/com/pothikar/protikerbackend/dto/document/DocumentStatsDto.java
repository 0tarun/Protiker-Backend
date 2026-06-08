package com.pothikar.protikerbackend.dto.document;

public class DocumentStatsDto {

    private long totalDocs;
    private long downloaded;
    private long drafts;
    private long submitted;

    public DocumentStatsDto(long totalDocs, long downloaded, long drafts, long submitted) {
        this.totalDocs = totalDocs;
        this.downloaded = downloaded;
        this.drafts = drafts;
        this.submitted = submitted;
    }

    public long getTotalDocs() {
        return totalDocs;
    }

    public void setTotalDocs(long totalDocs) {
        this.totalDocs = totalDocs;
    }

    public long getDownloaded() {
        return downloaded;
    }

    public void setDownloaded(long downloaded) {
        this.downloaded = downloaded;
    }

    public long getDrafts() {
        return drafts;
    }

    public void setDrafts(long drafts) {
        this.drafts = drafts;
    }

    public long getSubmitted() {
        return submitted;
    }

    public void setSubmitted(long submitted) {
        this.submitted = submitted;
    }
}
