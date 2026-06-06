package com.pothikar.protikerbackend.entity;

import com.pothikar.protikerbackend.enums.Specialization;
import jakarta.persistence.*;

@Entity
@Table(name = "aid_center_categories")
public class AidCenterCategory {

    @EmbeddedId
    private AidCenterCategoryId id = new AidCenterCategoryId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("centerId")
    @JoinColumn(name = "center_id")
    private AidCenters center;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id")
    private LegalCategories category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Specialization specialization = Specialization.SECONDARY;

    public AidCenterCategory(){

    }

    public AidCenterCategoryId getId() {
        return id;
    }

    public void setId(AidCenterCategoryId id) {
        this.id = id;
    }

    public AidCenters getCenter() {
        return center;
    }

    public void setCenter(AidCenters center) {
        this.center = center;
    }

    public LegalCategories getCategory() {
        return category;
    }

    public void setCategory(LegalCategories category) {
        this.category = category;
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }
}