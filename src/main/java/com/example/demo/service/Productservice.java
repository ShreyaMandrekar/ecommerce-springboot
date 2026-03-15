package com.example.demo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.Product;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.Productrepo;

@Service
public class Productservice {

	@Autowired
	private Productrepo productrepo;
	
	public void addProduct(Product product)
	{
	    validateProduct(product);
		productrepo.save(product);
	}
	
	public List<Product> getAllProductsForAdmin()
	{
	    return productrepo.findAll();
	}
	
	public Page<Product> getActiveProductsForUsers(Pageable pageable) 
	{
	    return productrepo.findByActiveTrueAndCategoryActiveTrue(pageable);
	}

	public Product showProduct(int id)
	{
	    return productrepo.getProductById(id);
	    
	}
	
	public void updateProductById(Product product)
	{
		Product p=productrepo.findById(product.getId()).orElseThrow(() -> 
	    new ResourceNotFoundException("Product not found with id: " + product.getId()));

		
		p.setBrandname(product.getBrandname());
		p.setCategory(product.getCategory());
		p.setDescription(product.getDescription());
		p.setDiscount(product.getDiscount());
		p.setName(product.getName());
		p.setPrice(product.getPrice());
		p.setStock(product.getStock());
		productrepo.save(p);
	}
	
	public void updateProductWithImage(Product product, MultipartFile file) throws IOException {

	    Product existingProduct = productrepo.findById(product.getId())
	            .orElseThrow(() ->
	                    new ResourceNotFoundException("Product not found with id: " + product.getId()));

	    existingProduct.setBrandname(product.getBrandname());
	    existingProduct.setCategory(product.getCategory());
	    existingProduct.setDescription(product.getDescription());
	    existingProduct.setDiscount(product.getDiscount());
	    existingProduct.setName(product.getName());
	    existingProduct.setPrice(product.getPrice());
	    existingProduct.setStock(product.getStock());

	
	    if (!file.isEmpty()) {

	        if (existingProduct.getImage() != null) {
	            Path oldPath = Paths.get("uploads/products", existingProduct.getImage());
	            Files.deleteIfExists(oldPath);
	        }

	    
	        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

	        Path uploadPath = Paths.get("uploads/products");
	        Files.createDirectories(uploadPath);

	        Path filePath = uploadPath.resolve(fileName);
	        Files.copy(file.getInputStream(), filePath);

	        existingProduct.setImage(fileName);
	    }

	    productrepo.save(existingProduct);
	}
	
	 @Value("${app.upload.dir}")
	    private String uploadDir;

	    public void deleteProductById(int id) {

	        Product product = productrepo.findById(id)
	        		.orElseThrow(() ->
	        	    new ResourceNotFoundException("Product not found with id: " + id));


	        if (product.getImage() != null && !product.getImage().isEmpty()) {

	            Path imagePath = Paths.get(
	                    uploadDir,
	                    "products",         
	                    product.getImage()
	            );

	            try {
	                Files.deleteIfExists(imagePath);
	                System.out.println("Deleted image: " + imagePath);
	            } catch (IOException e) {
	            	throw new BusinessException("Failed to delete image file");

	            }
	        }

	  
	        productrepo.deleteById(id);
	    }
	

	    public void toggleProductStatus(int id) {
	        Product product = productrepo.findById(id)
	        		.orElseThrow(() ->
	        	    new ResourceNotFoundException("Product not found with id: " + id));


	        product.setActive(!product.isActive());
	        productrepo.save(product);
	    }
	    
	    public Page<Product> getProductsByCategoryForUsers(int categoryId,Pageable pageable) {
	        return productrepo.findByCategoryIdAndActiveTrueAndCategoryActiveTrue(categoryId,pageable);
	    }

	    private void validateProduct(Product product) {

	        if (product.getName() == null || product.getName().trim().isEmpty())
	            throw new BusinessException("Product name is required");

	        if (product.getPrice() == null || product.getPrice().doubleValue() <= 0)
	            throw new BusinessException("Product price must be greater than 0");

	        if (product.getStock() < 0)
	            throw new BusinessException("Stock cannot be negative");

	        if (product.getDiscount() < 0 || product.getDiscount() > 100)
	            throw new BusinessException("Discount must be between 0 and 100");
	    }


}
