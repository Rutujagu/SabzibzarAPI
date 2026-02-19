package in.rutuja.Fruits.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import in.rutuja.Fruits.entity.Blog;

public interface BlogRepository extends JpaRepository<Blog, Long> {
}