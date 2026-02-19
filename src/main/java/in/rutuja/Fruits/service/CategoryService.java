package in.rutuja.Fruits.service;

import java.util.List;

import org.springframework.stereotype.Service;

import in.rutuja.Fruits.entity.Category;
import in.rutuja.Fruits.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository repo;

    public CategoryService(CategoryRepository repo) {
        this.repo = repo;
    }

    public Category save(Category category) {
        return repo.save(category);
    }

    public List<Category> getAll() {
        return repo.findAll();
    }
}
