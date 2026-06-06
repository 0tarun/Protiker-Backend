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
    private Short displayOrder =0;
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public LegalCategories(){

    }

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
}
