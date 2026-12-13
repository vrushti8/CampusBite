package com.example.campusbite.backend.service;

import com.example.campusbite.backend.api.CreateOrderRequest;
import com.example.campusbite.backend.api.MenuItemResponse;
import com.example.campusbite.backend.api.OrderResponse;
import com.example.campusbite.backend.model.CampusOrder;
import com.example.campusbite.backend.model.MenuItem;
import com.example.campusbite.backend.model.OrderLine;
import com.example.campusbite.backend.repository.CampusOrderRepository;
import com.example.campusbite.backend.repository.MenuItemRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CampusBiteService {
    private static final List<String> ORDER_STATUSES = List.of("PLACED", "PREPARING", "READY", "COMPLETED");
    private final MenuItemRepository menuItems;
    private final CampusOrderRepository orders;

    public CampusBiteService(MenuItemRepository menuItems, CampusOrderRepository orders) {
        this.menuItems = menuItems;
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenu() {
        return menuItems.findByAvailableTrueOrderByCategoryAscNameAsc().stream().map(MenuItemResponse::from).toList();
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        CampusOrder order = new CampusOrder(UUID.randomUUID().toString(), request.studentName().trim(),
                request.studentId().trim(), request.pickupTime().trim(), Instant.now());
        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderRequest.Item requested : request.items()) {
            MenuItem menuItem = menuItems.findById(requested.menuItemId())
                    .filter(MenuItem::isAvailable)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Menu item is unavailable: " + requested.menuItemId()));
            order.addItem(new OrderLine(menuItem, requested.quantity(), menuItem.getPrice()));
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(requested.quantity())));
        }
        order.setTotal(total);
        orders.save(order);
        return orders.findFullById(order.getId()).map(OrderResponse::from).orElseThrow();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String id) {
        return orders.findFullById(id).map(OrderResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getStudentOrders(String studentId) {
        return orders.findFullByStudentId(studentId).stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getStaffOrders() {
        return orders.findAllFull().stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse updateStatus(String id, String requestedStatus) {
        String status = requestedStatus.trim().toUpperCase(Locale.ROOT);
        if (!ORDER_STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be PLACED, PREPARING, READY, or COMPLETED");
        }
        CampusOrder order = orders.findFullById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (order.getStatus().equals(status)) return OrderResponse.from(order);
        int currentIndex = ORDER_STATUSES.indexOf(order.getStatus());
        int requestedIndex = ORDER_STATUSES.indexOf(status);
        if (requestedIndex != currentIndex + 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot change order status from " + order.getStatus() + " to " + status);
        }
        order.setStatus(status);
        return OrderResponse.from(order);
    }
}
