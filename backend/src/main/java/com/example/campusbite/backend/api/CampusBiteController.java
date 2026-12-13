package com.example.campusbite.backend.api;

import com.example.campusbite.backend.service.CampusBiteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CampusBiteController {
    private final CampusBiteService service;
    public CampusBiteController(CampusBiteService service) { this.service = service; }

    @GetMapping("/menu")
    public List<MenuItemResponse> getMenu() { return service.getMenu(); }

    @PostMapping("/orders")
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) { return service.createOrder(request); }

    @GetMapping("/orders/{id}")
    public OrderResponse getOrder(@PathVariable String id) { return service.getOrder(id); }

    @GetMapping("/orders/student/{studentId}")
    public List<OrderResponse> getStudentOrders(@PathVariable String studentId) { return service.getStudentOrders(studentId); }

    @GetMapping("/orders")
    public List<OrderResponse> getStaffOrders() { return service.getStaffOrders(); }

    @PatchMapping("/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable String id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.updateStatus(id, request.status());
    }
}
