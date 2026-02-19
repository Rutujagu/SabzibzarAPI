package in.rutuja.Fruits.controller;


import org.springframework.web.bind.annotation.*;

import in.rutuja.Fruits.entity.Category;
import in.rutuja.Fruits.service.CategoryService;

import java.util.List;


@RestController
@RequestMapping("/api/categories")
@CrossOrigin
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @PostMapping
    public Category addCategory(@RequestBody Category category) {
        return service.save(category);
    }

    @GetMapping
    public List<Category> getAll() {
        return service.getAll();
    }
}