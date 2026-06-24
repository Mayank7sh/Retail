package com.example.Backend.ProductCatalog.controller;

import com.example.Backend.ProductCatalog.model.Category;
import com.example.Backend.ProductCatalog.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/category")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<Category> createCategory(@RequestBody Category category){
        Category created = categoryService.createCategory(category);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/category")
    public List<Category> getAll(){
        return categoryService.getAll();
    }

    @GetMapping("/category/{category_id}")
    public ResponseEntity<Category> getById(@PathVariable("category_id") Long categoryId){
        Category c = categoryService.getById(categoryId);
        if (c == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(c);
    }

    @PatchMapping("/category/{category_id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<Category> updateCategory(@PathVariable("category_id") Long categoryId, @RequestBody Category updated){
        Category c = categoryService.updateCategory(categoryId, updated);
        return ResponseEntity.ok(c);
    }

    @DeleteMapping("/category/{category_id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<Void> deleteCategory(@PathVariable("category_id") Long categoryId){
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
