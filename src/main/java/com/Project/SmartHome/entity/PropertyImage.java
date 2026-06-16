package com.Project.SmartHome.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference; // 👈 এটি ইম্পোর্ট করা হলো

@Entity
@Table(name = "property_images")
public class PropertyImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Base64 ইমেজের সাইজ ফিক্স
    @Lob 
    @Column(name = "image_url", columnDefinition = "LONGTEXT")
    private String imageUrl;

    private Boolean isPrimary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    @JsonBackReference // 👈 ইনফিনিট লুপ ঠেকানোর জন্য এটি যুক্ত করা হলো
    private Property property;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean isPrimary) { this.isPrimary = isPrimary; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }
}