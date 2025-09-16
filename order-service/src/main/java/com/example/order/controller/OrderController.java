package com.example.order.controller;

import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderRepository repository;
    private final WebClient.Builder webClientBuilder;

    public OrderController(OrderRepository repository, WebClient.Builder webClientBuilder) {
        this.repository = repository;
        this.webClientBuilder = webClientBuilder;
    }

    @PostMapping
    public Order placeOrder(@RequestBody Order order) {
        Boolean available = webClientBuilder.build()
            .get()
            .uri("http://localhost:8081/products/" + order.getProductId())
            .retrieve()
            .bodyToMono(Object.class)
            .map(product -> true)
            .block();

        if (available != null && available) {
            order.setStatus("Pending");
            order.setOrderDate(LocalDateTime.now());
            return repository.save(order);
        }
        return null;
    }

    @GetMapping
    public List<Order> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Order updateStatus(@PathVariable Long id, @RequestBody Order updated) {
        return repository.findById(id).map(o -> {
            o.setStatus(updated.getStatus());
            return repository.save(o);
        }).orElse(null);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}
