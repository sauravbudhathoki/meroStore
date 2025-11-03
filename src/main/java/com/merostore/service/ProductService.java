package com.merostore.service;

import com.merostore.entity.Product;
import com.merostore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Product saveProduct(Product product) {
        return repo.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        existing.setName(updatedProduct.getName());
        existing.setSku(updatedProduct.getSku());
        existing.setDescription(updatedProduct.getDescription());
        existing.setCurrency(updatedProduct.getCurrency());
        existing.setPrice(updatedProduct.getPrice());
        existing.setStock(updatedProduct.getStock());
        existing.setImageName(updatedProduct.getImageName());

        return repo.save(existing);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!repo.existsById(id)) throw new RuntimeException("Product not found");
        repo.deleteById(id);
    }


    public List<Product> listAll() {
        return repo.findAll();
    }

    public Product getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Transactional
    public void decrementStock(Long productId, int qty) {
        var pOpt = repo.findByIdForUpdate(productId);
        var p = pOpt.orElseThrow(() -> new RuntimeException("Product not found"));
        if (p.getStock() < qty) throw new RuntimeException("Insufficient stock");
        p.setStock(p.getStock() - qty);
        repo.save(p);
    }
}
