package com.example.Backend.ProductCatalog.controller;

import com.example.Backend.ProductCatalog.model.ProductVariant;
import com.example.Backend.ProductCatalog.service.ProductVariantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductVariantController {

    @Autowired
    private ProductVariantService variantService;

    @PostMapping("/product/{product_id}/variant")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ProductVariant> createVariant(@PathVariable("product_id") Long productId, @RequestBody ProductVariant variant){
        ProductVariant created = variantService.createVariant(productId, variant);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/product/{product_id}/variant")
    public List<ProductVariant> getVariants(@PathVariable("product_id") Long productId){
        return variantService.getVariantsByProduct(productId);
    }

    @GetMapping("/product/{product_id}/variant/{variant_id}")
    public ResponseEntity<ProductVariant> getVariant(@PathVariable("product_id") Long productId, @PathVariable("variant_id") Long variantId){
        ProductVariant v = variantService.getVariant(variantId);
        if (v == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(v);
    }

    @PatchMapping("/product/{product_id}/variant/{variant_id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ProductVariant> updateVariant(@PathVariable("product_id") Long productId, @PathVariable("variant_id") Long variantId, @RequestBody ProductVariant updated){
        ProductVariant v = variantService.updateVariant(productId, variantId, updated);
        return ResponseEntity.ok(v);
    }

    @DeleteMapping("/product/{product_id}/variant/{variant_id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<Void> deleteVariant(@PathVariable("product_id") Long productId, @PathVariable("variant_id") Long variantId){
        variantService.deleteVariant(variantId);
        return ResponseEntity.noContent().build();
    }
}
