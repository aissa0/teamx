package com.boutique.vetements.model;

import org.junit.jupiter.api.Test;

import com.boutique.maison.model.Product;
import com.boutique.maison.model.ProductImage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class ProductTest {

    @Test
    void getPrimaryImage_returnsNull_whenImagesIsNull() {
        Product product = new Product();
        assertThat(product.getPrimaryImage()).isNull();
    }

    @Test
    void getPrimaryImage_returnsNull_whenImagesIsEmpty() {
        Product product = new Product();
        product.setImages(new ArrayList<>());
        assertThat(product.getPrimaryImage()).isNull();
    }

    @Test
    void getPrimaryImage_returnsFirstImage_whenNoneIsMarkedPrimary() {
        Product product = new Product();
        ProductImage img1 = new ProductImage();
        img1.setMainImage(false);
        img1.setSortOrder(1);
        ProductImage img2 = new ProductImage();
        img2.setMainImage(false);
        img2.setSortOrder(2);
        product.setImages(List.of(img1, img2));
        assertThat(product.getPrimaryImage()).isSameAs(img1);
    }

    @Test
    void getPrimaryImage_returnsMarkedPrimary() {
        Product product = new Product();
        ProductImage img1 = new ProductImage();
        img1.setMainImage(false);
        ProductImage img2 = new ProductImage();
        img2.setMainImage(true);
        product.setImages(List.of(img1, img2));
        assertThat(product.getPrimaryImage()).isSameAs(img2);
    }

    @Test
    void defaultActive_isTrue() {
        Product product = new Product();
        assertThat(product.isActive()).isTrue();
    }

    @Test
    void settersAndGetters_work() {
        Product product = new Product();
        product.setName("T-Shirt");
        product.setSlug("t-shirt");
        product.setDescription("A nice shirt");
        product.setBasePrice(new BigDecimal("25000"));
        product.setActive(false);

        assertThat(product.getName()).isEqualTo("T-Shirt");
        assertThat(product.getSlug()).isEqualTo("t-shirt");
        assertThat(product.getDescription()).isEqualTo("A nice shirt");
        assertThat(product.getBasePrice()).isEqualByComparingTo("25000");
        assertThat(product.isActive()).isFalse();
    }

    @Test
    void createdAt_isSetAutomatically() {
        Product product = new Product();
        assertThat(product.getCreatedAt()).isNotNull();
    }
}
