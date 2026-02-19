package in.rutuja.Fruits.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import in.rutuja.Fruits.entity.Category;
import in.rutuja.Fruits.entity.Product;
import in.rutuja.Fruits.repository.CategoryRepository;
import in.rutuja.Fruits.service.ProductService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class ProductController {

    @Value("${upload.path}")
    private String uploadPath;

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductService productService,
                             CategoryRepository categoryRepository) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
    }

    // ================= GET ALL PRODUCTS =================
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAll();
    }

    // ================= ADD PRODUCT =================
    @PostMapping(consumes = "multipart/form-data")
    public Product addProduct(
            @RequestParam("productName") String productName,
            @RequestParam("price500gm") double price500gm,
            @RequestParam("price1kg") double price1kg,
            @RequestParam("price2kg") double price2kg,
            @RequestParam("price5kg") double price5kg,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("image") MultipartFile image
    ) throws Exception {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
        Path filePath = uploadDir.resolve(fileName);
        Files.write(filePath, image.getBytes());

        Product product = new Product();
        product.setProductName(productName);
        product.setPrice500gm(price500gm);
        product.setPrice1kg(price1kg);
        product.setPrice2kg(price2kg);
        product.setPrice5kg(price5kg);
        product.setImagePath(fileName);
        product.setCategory(category);

        return productService.save(product);
    }

    // ================= UPDATE PRODUCT =================
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Product> updateProduct(
            @PathVariable("id") Long id,
            @RequestParam("productName") String productName,
            @RequestParam("price500gm") double price500gm,
            @RequestParam("price1kg") double price1kg,
            @RequestParam("price2kg") double price2kg,
            @RequestParam("price5kg") double price5kg,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        try {
            Product product = productService.getById(id);
            if (product == null) {
                return ResponseEntity.notFound().build(); // Triggered if ID doesn't exist
            }

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            product.setProductName(productName);
            product.setPrice500gm(price500gm);
            product.setPrice1kg(price1kg);
            product.setPrice2kg(price2kg);
            product.setPrice5kg(price5kg);
            product.setCategory(category);

            if (image != null && !image.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                Path filePath = Paths.get(uploadPath).resolve(fileName);
                Files.write(filePath, image.getBytes());
                product.setImagePath(fileName);
            }

            return ResponseEntity.ok(productService.save(product));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= DELETE PRODUCT =================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        try {
            Product product = productService.getById(id);
            if (product != null) {
                // Remove the image file from storage
                Path filePath = Paths.get(uploadPath).resolve(product.getImagePath());
                Files.deleteIfExists(filePath);
                
                productService.delete(id);
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/image/{imageName:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String imageName) {
        try {
            Path imagePath = Paths.get(uploadPath).resolve(imageName).normalize();
            Resource resource = new UrlResource(imagePath.toUri());
            if (!resource.exists()) return ResponseEntity.notFound().build();
            return ResponseEntity.ok().body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}