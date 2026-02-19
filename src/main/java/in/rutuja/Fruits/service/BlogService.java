package in.rutuja.Fruits.service;

import in.rutuja.Fruits.entity.Blog;
import in.rutuja.Fruits.repository.BlogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService {

    private final BlogRepository blogRepository;

    public BlogService(BlogRepository blogRepository) {
        this.blogRepository = blogRepository;
    }

    // Existing: Save or Update blog
    public Blog save(Blog blog) {
        return blogRepository.save(blog);
    }

    // Existing: Get all blogs
    public List<Blog> getAll() {
        return blogRepository.findAll();
    }

    // NEW: Find a specific blog by ID (used for Update and Delete validation)
    public Blog getById(Long id) {
        return blogRepository.findById(id).orElse(null);
    }

    // NEW: Delete a blog from the database
    public void delete(Long id) {
        blogRepository.deleteById(id);
    }
}