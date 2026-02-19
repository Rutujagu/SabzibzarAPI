package in.rutuja.Fruits.service;

import java.util.List;
import org.springframework.stereotype.Service;
import in.rutuja.Fruits.entity.Product;
import in.rutuja.Fruits.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public Product save(Product product) {
        return repo.save(product);
    }

    public List<Product> getAll() {
        return repo.findAll();
    }

    public Product getById(Long id) {
        // Correctly returns the Product if it exists, or null otherwise
        return repo.findById(id).orElse(null);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}