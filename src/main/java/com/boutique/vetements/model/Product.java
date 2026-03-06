package com.boutique.vetements.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String metaTitle;
    private String metaDescription;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ProductVariant> variants;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<ProductImage> images;

    public ProductImage getPrimaryImage() {
        if (images == null || images.isEmpty())
            return null;
        return images.stream().filter(ProductImage::isPrimary).findFirst().orElse(images.get(0));
    }
}
