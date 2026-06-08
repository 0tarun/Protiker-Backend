package com.pothikar.protikerbackend.dto.document;

public class CategoryDto {

    private Short id;
    private String slug;
    private String nameBn;
    private String nameEn;
    private String iconKey;

    public CategoryDto() {
    }

    public CategoryDto(Short id, String slug, String nameBn, String nameEn, String iconKey) {
        this.id = id;
        this.slug = slug;
        this.nameBn = nameBn;
        this.nameEn = nameEn;
        this.iconKey = iconKey;
    }

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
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
}
