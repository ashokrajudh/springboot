package com.nash.nashecom.services;

import com.nash.nashecom.exceptions.ResourceNotFoundException;
import com.nash.nashecom.models.Product;
import com.nash.nashecom.repos.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    public List<Product> getAllProducts() {

       return productRepository.findAll();

    }

    public Product getProductById(int id) {
          return productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Product not found with id: " +id));
    }

    public Product addOrUpdateProduct(Product product, MultipartFile image) throws IOException {
        product.setImageName(image.getOriginalFilename());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());
        return productRepository.save(product);
    }

    public void deleteProductById(int id) {

        productRepository.deleteById(id);
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword);
    }
}
