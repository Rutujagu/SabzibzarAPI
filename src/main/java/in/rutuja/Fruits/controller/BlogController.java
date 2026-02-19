package in.rutuja.Fruits.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import in.rutuja.Fruits.entity.Blog;
import in.rutuja.Fruits.service.BlogService;

@RestController
@RequestMapping("/api/blogs")
@CrossOrigin(origins = "*")
public class BlogController {

    @Value("${upload.blog.path}")
    private String blogUploadPath;

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    // ================= ADD BLOG POST =================
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Blog> createBlog(
            @RequestParam String header,
            @RequestParam String description,
            @RequestParam MultipartFile image
    ) {
        try {
            if (image.isEmpty()) {
                throw new RuntimeException("Image is empty");
            }

            Path uploadDir = Paths.get(blogUploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Path filePath = uploadDir.resolve(fileName);
            Files.write(filePath, image.getBytes());

            Blog blog = new Blog();
            blog.setHeader(header);
            blog.setDescription(description);
            blog.setImagePath(fileName);
            blog.setAddedDate(LocalDateTime.now()); 

            return ResponseEntity.ok(blogService.save(blog));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= GET ALL BLOGS =================
    @GetMapping
    public List<Blog> getAllBlogs() {
        return blogService.getAll();
    }

    // ================= GET BLOG IMAGE =================
    @GetMapping("/image/{imageName:.+}")
    public ResponseEntity<Resource> getBlogImage(@PathVariable String imageName) {
        try {
            Path imagePath = Paths.get(blogUploadPath).resolve(imageName).normalize();
            Resource resource = new UrlResource(imagePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(imagePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .header("Content-Type", contentType)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= UPDATE BLOG =================
    @PutMapping("/{id}")
    public ResponseEntity<Blog> updateBlog(
            @PathVariable Long id,
            @RequestParam String header,
            @RequestParam String description,
            @RequestParam(required = false) MultipartFile image
    ) {
        try {
            Optional<Blog> existingBlogOpt = Optional.ofNullable(blogService.getById(id));
            if (existingBlogOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Blog blog = existingBlogOpt.get();
            blog.setHeader(header);
            blog.setDescription(description);

            // Update image only if a new one is provided
            if (image != null && !image.isEmpty()) {
                // Optional: Delete old image file from disk here
                String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                Path filePath = Paths.get(blogUploadPath).resolve(fileName);
                Files.write(filePath, image.getBytes());
                blog.setImagePath(fileName);
            }

            return ResponseEntity.ok(blogService.save(blog));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= DELETE BLOG =================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id) {
        try {
            Blog blog = blogService.getById(id);
            if (blog != null) {
                // Delete image file from disk
                Path filePath = Paths.get(blogUploadPath).resolve(blog.getImagePath());
                Files.deleteIfExists(filePath);
                
                blogService.delete(id);
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}