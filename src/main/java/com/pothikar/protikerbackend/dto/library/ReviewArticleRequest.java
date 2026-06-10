package com.pothikar.protikerbackend.dto.library;

public class ReviewArticleRequest {

    private boolean approve;
    private String rejectionReason;

    public ReviewArticleRequest() {
    }

    public boolean isApprove() {
        return approve;
    }

    public void setApprove(boolean approve) {
        this.approve = approve;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}
