package com.pothikar.protikerbackend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "case_milestones")
public class CaseMilestones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_log_id", nullable = false)
    private UserCaseLogs caseLog;

    @Column(name = "milestone_bn", length = 255, nullable = false)
    private String milestoneBn;

    @Column(name = "milestone_date")
    private LocalDate milestoneDate;

    @Column(name = "description_bn", columnDefinition = "TEXT")
    private String descriptionBn;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public CaseMilestones(){

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserCaseLogs getCaseLog() {
        return caseLog;
    }

    public void setCaseLog(UserCaseLogs caseLog) {
        this.caseLog = caseLog;
    }

    public String getMilestoneBn() {
        return milestoneBn;
    }

    public void setMilestoneBn(String milestoneBn) {
        this.milestoneBn = milestoneBn;
    }

    public LocalDate getMilestoneDate() {
        return milestoneDate;
    }

    public void setMilestoneDate(LocalDate milestoneDate) {
        this.milestoneDate = milestoneDate;
    }

    public String getDescriptionBn() {
        return descriptionBn;
    }

    public void setDescriptionBn(String descriptionBn) {
        this.descriptionBn = descriptionBn;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}