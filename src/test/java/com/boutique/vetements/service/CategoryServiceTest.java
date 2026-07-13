package com.boutique.vetements.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.boutique.maison.model.Category;
import com.boutique.maison.repository.CategoryRepository;
import com.boutique.maison.service.CategoryService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getAllCategories_returnsAllCategories() {
        Category c1 = new Category();
        c1.setName("Hommes");
        Category c2 = new Category();
        c2.setName("Femmes");
        when(categoryRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Category> result = categoryService.getAllCategories();

        assertThat(result).hasSize(2);
        verify(categoryRepository).findAll();
    }

    @Test
    void getRootCategories_returnsOnlyRootCategories() {
        Category root = new Category();
        root.setName("Root");
        when(categoryRepository.findByParentIsNull()).thenReturn(List.of(root));

        List<Category> result = categoryService.getRootCategories();

        assertThat(result).hasSize(1);
        verify(categoryRepository).findByParentIsNull();
    }

    @Test
    void findBySlug_returnsCategory_whenFound() {
        Category category = new Category();
        category.setSlug("hommes");
        when(categoryRepository.findBySlug("hommes")).thenReturn(Optional.of(category));

        Optional<Category> result = categoryService.findBySlug("hommes");

        assertThat(result).isPresent();
        assertThat(result.get().getSlug()).isEqualTo("hommes");
    }

    @Test
    void findBySlug_returnsEmpty_whenNotFound() {
        when(categoryRepository.findBySlug("unknown")).thenReturn(Optional.empty());

        assertThat(categoryService.findBySlug("unknown")).isEmpty();
    }

    @Test
    void findById_returnsCategory_whenFound() {
        Category category = new Category();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThat(categoryService.findById(1L)).isPresent();
    }

    @Test
    void findById_returnsEmpty_whenNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(categoryService.findById(99L)).isEmpty();
    }
}
