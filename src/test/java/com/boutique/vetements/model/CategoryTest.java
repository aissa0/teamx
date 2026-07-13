package com.boutique.vetements.model;

import org.junit.jupiter.api.Test;

import com.boutique.maison.model.Category;

import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class CategoryTest {

    @Test
    void settersAndGetters_work() {
        Category category = new Category();
        category.setName("Hommes");
        category.setSlug("hommes");

        assertThat(category.getName()).isEqualTo("Hommes");
        assertThat(category.getSlug()).isEqualTo("hommes");
        assertThat(category.getParent()).isNull();
    }

    @Test
    void parentChildRelationship_works() {
        Category parent = new Category();
        parent.setName("Vêtements");
        parent.setSlug("vetements");

        Category child = new Category();
        child.setName("T-Shirts");
        child.setSlug("t-shirts");
        child.setParent(parent);
        parent.setChildren(List.of(child));

        assertThat(child.getParent()).isSameAs(parent);
        assertThat(parent.getChildren()).containsExactly(child);
    }

    @Test
    void rootCategory_hasNullParent() {
        Category root = new Category();
        root.setName("Root");
        root.setSlug("root");
        assertThat(root.getParent()).isNull();
    }
}
