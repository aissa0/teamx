package com.boutique.maison.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hero_slides")
public class HeroSlide {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String subtitle;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String altText;

    private String eyebrow;

    @Column(name = "button1_text")
    private String button1Text;

    @Column(name = "button1_link")
    private String button1Link;

    @Column(name = "button2_text")
    private String button2Text;

    @Column(name = "button2_link")
    private String button2Link;

    private int sortOrder;

    private boolean active = true;

    private LocalDateTime createdAt;

    public HeroSlide() {}

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAltText() { return altText; }
    public void setAltText(String altText) { this.altText = altText; }

    public String getEyebrow() { return eyebrow; }
    public void setEyebrow(String eyebrow) { this.eyebrow = eyebrow; }

    public String getButton1Text() { return button1Text; }
    public void setButton1Text(String button1Text) { this.button1Text = button1Text; }

    public String getButton1Link() { return button1Link; }
    public void setButton1Link(String button1Link) { this.button1Link = button1Link; }

    public String getButton2Text() { return button2Text; }
    public void setButton2Text(String button2Text) { this.button2Text = button2Text; }

    public String getButton2Link() { return button2Link; }
    public void setButton2Link(String button2Link) { this.button2Link = button2Link; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}