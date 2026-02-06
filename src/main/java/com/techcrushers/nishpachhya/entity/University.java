package com.techcrushers.nishpachhya.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "universities")
@PrimaryKeyJoinColumn(name = "user_id")
@Getter
@Setter
public class University extends User implements Serializable {
    private String country;
    private Double minGpaRequired;
    private Double averageTuitionFee;
    private String websiteUrl;
}
