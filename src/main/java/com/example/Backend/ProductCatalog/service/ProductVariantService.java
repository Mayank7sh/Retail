package com.example.Backend.ProductCatalog.service;

import com.example.Backend.ProductCatalog.model.Product;
import com.example.Backend.ProductCatalog.model.ProductVariant;
import com.example.Backend.ProductCatalog.repository.ProductRepository;
import com.example.Backend.ProductCatalog.repository.ProductVariantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductVariantService {

    @Autowired
    private ProductVariantRepository variantRepository;

    @Autowired
    private ProductRepository productRepository;

    private Product fetchProduct(Long productId) {
        return productRepository.findById(productId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Product not found with id: " + productId));
    }

    public ProductVariant createVariant(Long productId, ProductVariant variant) {
        Product product = fetchProduct(productId);
        variant.setProduct(product);
        return variantRepository.save(variant);
    }

    public List<ProductVariant> getVariantsByProduct(Long productId) {
        return variantRepository.findByProduct_ProductId(productId);
    }

    public ProductVariant getVariant(Long variantId) {
        return variantRepository.findById(variantId).orElse(null);
    }

    public ProductVariant updateVariant(Long productId, Long variantId, ProductVariant updated) {
        ProductVariant existing = variantRepository.findById(variantId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found"));

        if (updated.getAttribute() != null) existing.setAttribute(updated.getAttribute());
        if (updated.getAttributeValue() != null) existing.setAttributeValue(updated.getAttributeValue());
        if (updated.getPrice() != null) existing.setPrice(updated.getPrice());
        if (updated.getSku() != null) existing.setSku(updated.getSku());
        if (updated.getStockQuantity() != null) existing.setStockQuantity(updated.getStockQuantity());

      
        if (productId != null && (existing.getProduct() == null ||
                !productId.equals(existing.getProduct().getProductId()))) {
            existing.setProduct(fetchProduct(productId));
        }

        return variantRepository.save(existing);
    }

    public void deleteVariant(Long variantId) {
        if (!variantRepository.existsById(variantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found");
        }
        variantRepository.deleteById(variantId);
    }
}
