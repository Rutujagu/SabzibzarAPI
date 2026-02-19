package in.rutuja.Fruits.controller;

import in.rutuja.Fruits.entity.Order;
import in.rutuja.Fruits.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity; // Added for better responses

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // --- 1. TEST ENDPOINT ---
    // Try this in Postman: GET http://localhost:8080/api/orders/test
    @GetMapping("/test")
    public String test() {
        return "Order Controller is working!";
    }

    // --- 2. GET ALL ORDERS ---
    // Postman: GET http://localhost:8080/api/orders
    @GetMapping("")
    public List<Order> getAllOrders() {
        System.out.println("Fetching all orders..."); // Log to console
        return orderRepository.findAll();
    }

    // --- 3. POST CHECKOUT ---
    // Postman: POST http://localhost:8080/api/orders/checkout
    @PostMapping("/checkout")
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
        try {
            order.setOrderDate(LocalDateTime.now());
            Order savedOrder = orderRepository.save(order);
            System.out.println("Order saved with ID: " + savedOrder.getId());
            return ResponseEntity.ok(savedOrder);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // --- 4. GET BY ID ---
    // Postman: GET http://localhost:8080/api/orders/1
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}