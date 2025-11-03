package com.merostore.controller;

import com.merostore.dto.ProductDto;
import com.merostore.entity.Product;
import com.merostore.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {
    private final ProductService service;
    private static final String UPLOAD_DIR = "uploads/";

    public ProductController(ProductService service) {
        this.service = service;
    }

//    @PostMapping("/api/addProduct")
//    public ResponseEntity<?> addProduct(@RequestBody ProductDto productDto) {
//        Product product = service.addProduct(productDto);
//    }

    //Only admin can add products
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
//    public ResponseEntity<Product> addProduct(@RequestBody Product  product) {
//        Product saved=service.saveProduct(product);
//        return ResponseEntity.ok(saved);
//    }
    public ResponseEntity<Product> addProduct(
            @RequestParam("name") String name,
            @RequestParam("sku") String sku,
            @RequestParam("description") String description,
            @RequestParam("price") Long price,
            @RequestParam("currency")  String currency,
            @RequestParam("stock") Integer stock,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            String fileName = null;
            if (file != null && !file.isEmpty()) {
                fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = Paths.get(UPLOAD_DIR + fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            }

            Product product = new Product();
            product.setName(name);
            product.setSku(sku);
            product.setDescription(description);
            product.setPrice(price);
            product.setCurrency(currency);
            product.setStock(stock);
            product.setImageName(fileName);

            Product saved = service.saveProduct(product);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }


    // Only admin can delete products
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        service.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    //Only admin can update products
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product updated = service.updateProduct(id, product);
        return ResponseEntity.ok(updated);
    }

      //Anyone can view all products
    @GetMapping
    public List<ProductDto> list() {
        return service.listAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    //Anyone can view single product
    @GetMapping("/{id}")
    public ProductDto get(@PathVariable Long id) {
        return toDto(service.getById(id));
    }

    private ProductDto toDto(Product p) {
        return new ProductDto(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getImageName());
    }
}
