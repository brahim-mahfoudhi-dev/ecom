package com.telusko.ecom_proj.service;

import com.telusko.ecom_proj.model.Product;
import com.telusko.ecom_proj.repository.ProductRepo;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ProductService {

    private final ProductRepo repo;

    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    public Product getProductById(int id) {
        return repo.findById(id).orElse(new Product());
    }

    public Product addProduct(Product product, MultipartFile imageFile) throws IOException {
        Product newProduct = Product.builder().name(product.getName()).description(product.getDescription()).price(product.getPrice()).brand(product.getBrand()).category(product.getCategory()).releaseDate(product.getReleaseDate()).productAvailable(product.isProductAvailable()).stockQuantity(product.getStockQuantity()).imageName(imageFile.getOriginalFilename()).imageType(imageFile.getContentType()).imageData(imageFile.getBytes()).build();

        return repo.save(newProduct);

    }

    public Product updateProduct(int productId, Product updatedProduct, MultipartFile imageFile) throws IOException {
        Product existingProduct = repo.findById(productId).orElseThrow(() -> new EntityNotFoundException("Product not found with id " + productId));
        byte[] imageData = existingProduct.getImageData();
        String imageName = existingProduct.getImageName();
        String imageType = existingProduct.getImageType();

        if (imageFile != null && !imageFile.isEmpty()) {
            imageData = imageFile.getBytes();
            imageName = imageFile.getOriginalFilename();
            imageType = imageFile.getContentType();
        }
        Product newProduct = Product.builder()
                .id(existingProduct.getId())
                .name(updatedProduct.getName())
                .price(updatedProduct.getPrice())
                .description(updatedProduct.getDescription())
                .category(updatedProduct.getCategory())
                .stockQuantity(updatedProduct.getStockQuantity())
                .productAvailable(updatedProduct.isProductAvailable())
                .imageData(imageData)
                .imageName(imageName)
                .imageType(imageType)
                .build();

        return repo.save(newProduct);
    }

    public void deleteProduct(int productId) {
        repo.deleteById(productId);
    }

    public List<Product> searchProducts(String keyword) {
        return repo.searchProducts(keyword);
    }
}
