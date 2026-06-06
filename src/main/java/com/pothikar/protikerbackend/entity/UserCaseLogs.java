package com.pothikar.protikerbackend.entity;

import com.pothikar.protikerbackend.enums.CaseStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_case_logs", indexes = {
        @Index(name = "idx_ucl_user", columnList = "user_id"),
        @Index(name = "idx_ucl_public", columnList = "is_public")
})
public class UserCaseLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSessions session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private LegalCategories category;

    @Column(name = "title_bn", length = 255, nullable = false)
    private String titleBn;

    @Column(name = "summary_bn", columnDefinition = "TEXT", nullable = false)
    private String summaryBn;

    @Enumerated(EnumType.STRING)
    @Column(name = "case_status", nullable = false)
    private CaseStatus caseStatus = CaseStatus.ONGOING;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic = false;

    @Column(name = "is_anonymous", nullable = false)
    private boolean isAnonymous = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public UserCaseLogs(){

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ChatSessions getSession() {
        return session;
    }

    public void setSession(ChatSessions session) {
        this.session = session;
    }

    public LegalCategories getCategory() {
        return category;
    }

    public void setCategory(LegalCategories category) {
        this.category = category;
    }

    public String getTitleBn() {
        return titleBn;
    }

    public void setTitleBn(String titleBn) {
        this.titleBn = titleBn;
    }

    public String getSummaryBn() {
        return summaryBn;
    }

    public void setSummaryBn(String summaryBn) {
        this.summaryBn = summaryBn;
    }

    public CaseStatus getCaseStatus() {
        return caseStatus;
    }

    public void setCaseStatus(CaseStatus caseStatus) {
        this.caseStatus = caseStatus;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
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