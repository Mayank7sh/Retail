package com.example.Backend.ProductCatalog.service;

import com.example.Backend.ProductCatalog.model.Category;
import com.example.Backend.ProductCatalog.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    private void validateParentCategoryId(Long parentCategoryId, Long selfId) {
        if (!categoryRepository.existsById(parentCategoryId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Parent category not found with id: " + parentCategoryId);
        }
        if (selfId != null && parentCategoryId.equals(selfId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Category cannot be its own parent");
        }
    }

    public Category createCategory(Category category) {
        if (category.getParentCategoryId() != null) {
            validateParentCategoryId(category.getParentCategoryId(), null);
        }
        return categoryRepository.save(category);
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public Category updateCategory(Long id, Category updated) {
        Category existing = categoryRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Category not found with id: " + id));

        if (updated.getCategoryName() != null)
            existing.setCategoryName(updated.getCategoryName());

        if (updated.getStatus() != null)
            existing.setStatus(updated.getStatus());

        if (updated.getParentCategoryId() != null) {
            validateParentCategoryId(updated.getParentCategoryId(), id);
            existing.setParentCategoryId(updated.getParentCategoryId());
        }

        return categoryRepository.save(existing);
    }

    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
}