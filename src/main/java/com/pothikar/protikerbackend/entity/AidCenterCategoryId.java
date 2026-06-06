package com.pothikar.protikerbackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;


@Embeddable
public class AidCenterCategoryId implements Serializable {
    @Column(name = "center_id")
    private Long centerId;

    @Column(name = "category_id")
    private Short categoryId;
}
