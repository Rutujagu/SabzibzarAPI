package in.rutuja.Fruits.repository;

import in.rutuja.Fruits.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Custom query to show newest orders first
    List<Order> findAllByOrderByOrderDateDesc();
}