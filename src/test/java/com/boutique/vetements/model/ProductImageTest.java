package com.boutique.vetements.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import com.boutique.maison.model.ProductImage;

class ProductImageTest {

    @Test
    void isPrimary_returnsTrue_whenMainImageIsTrue() {
        ProductImage image = new ProductImage();
        image.setMainImage(true);
        assertThat(image.isPrimary()).isTrue();
    }

    @Test
    void isPrimary_returnsFalse_whenMainImageIsFalse() {
        ProductImage image = new ProductImage();
        image.setMainImage(false);
        assertThat(image.isPrimary()).isFalse();
    }

    @Test
    void settersAndGetters_work() {
        ProductImage image = new ProductImage();
        image.setImageUrl("/uploads/photo.jpg");
        image.setAltText("Photo du produit");
        image.setSortOrder(2);

        assertThat(image.getImageUrl()).isEqualTo("/uploads/photo.jpg");
        assertThat(image.getAltText()).isEqualTo("Photo du produit");
        assertThat(image.getSortOrder()).isEqualTo(2);
    }
}
