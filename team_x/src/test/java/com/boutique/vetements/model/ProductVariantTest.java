package com.boutique.vetements.model;

import org.junit.jupiter.api.Test;

import com.boutique.maison.model.Product;
import com.boutique.maison.model.ProductVariant;

import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class ProductVariantTest {

    @Test
    void getEffectivePrice_returnsPriceOverride_whenSet() {
        Product product = new Product();
        product.setBasePrice(new BigDecimal("50000"));

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setPriceOverride(new BigDecimal("45000"));

        assertThat(variant.getEffectivePrice()).isEqualByComparingTo("45000");
    }

    @Test
    void getEffectivePrice_returnsBasePrice_whenOverrideIsNull() {
        Product product = new Product();
        product.setBasePrice(new BigDecimal("50000"));

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setPriceOverride(null);

        assertThat(variant.getEffectivePrice()).isEqualByComparingTo("50000");
    }

    @Test
    void settersAndGetters_work() {
        ProductVariant variant = new ProductVariant();
        variant.setSize("M");
        variant.setColor("Bleu");
        variant.setColorHex("#0000FF");
        variant.setStockQuantity(10);
        variant.setSku("SKU-001");

        assertThat(variant.getSize()).isEqualTo("M");
        assertThat(variant.getColor()).isEqualTo("Bleu");
        assertThat(variant.getColorHex()).isEqualTo("#0000FF");
        assertThat(variant.getStockQuantity()).isEqualTo(10);
        assertThat(variant.getSku()).isEqualTo("SKU-001");
    }
}
