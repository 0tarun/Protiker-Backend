package com.pothikar.protikerbackend.entity;
import com.pothikar.protikerbackend.enums.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "aid_centers")
public class AidCenters {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name_bn", length = 200, nullable = false)
    private String nameBn;

    @Column(name = "name_en", length = 200, nullable = false)
    private String nameEn;

    @Column(name = "short_name", length = 80)
    private String shortName;

    @Column(length = 120, nullable = false, unique = true)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(name = "center_type", nullable = false)
    private CenterType centerType;

    @Column(length = 60, nullable = false)
    private String division;

    @Column(length = 60, nullable = false)
    private String district;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "is_free", nullable = false)
    private boolean isFree = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerifiedStatus verified = VerifiedStatus.COMMUNITY;

    @Column(name = "avg_safety_rating", precision = 3, scale = 2)
    private BigDecimal avgSafetyRating;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AidCenters(){

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public CenterType getCenterType() {
        return centerType;
    }

    public void setCenterType(CenterType centerType) {
        this.centerType = centerType;
    }

    public String getDivision() {
        return division;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public boolean isFree() {
        return isFree;
    }

    public void setFree(boolean free) {
        isFree = free;
    }

    public VerifiedStatus getVerified() {
        return verified;
    }

    public void setVerified(VerifiedStatus verified) {
        this.verified = verified;
    }

    public BigDecimal getAvgSafetyRating() {
        return avgSafetyRating;
    }

    public void setAvgSafetyRating(BigDecimal avgSafetyRating) {
        this.avgSafetyRating = avgSafetyRating;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}