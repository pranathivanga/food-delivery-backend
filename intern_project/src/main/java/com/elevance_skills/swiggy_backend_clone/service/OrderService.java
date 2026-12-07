package com.elevance_skills.swiggy_backend_clone.service;

import com.elevance_skills.swiggy_backend_clone.dto.CreateOrderRequest;
import com.elevance_skills.swiggy_backend_clone.model.MenuItem;
import com.elevance_skills.swiggy_backend_clone.model.Order;
import com.elevance_skills.swiggy_backend_clone.model.OrderItem;
import com.elevance_skills.swiggy_backend_clone.model.OrderStatusEvent;
import com.elevance_skills.swiggy_backend_clone.model.Restaurant;
import com.elevance_skills.swiggy_backend_clone.model.User;
import com.elevance_skills.swiggy_backend_clone.repository.OrderRepository;
import com.elevance_skills.swiggy_backend_clone.repository.RestaurantRepository;
import com.elevance_skills.swiggy_backend_clone.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final FraudDetectionService fraudDetectionService;
    private final SurgePricingService surgePricingService;
    private final DeliveryAssignmentService deliveryAssignmentService;

    public OrderService(OrderRepository orderRepository, RestaurantRepository restaurantRepository,
                        UserRepository userRepository, FraudDetectionService fraudDetectionService,
                        SurgePricingService surgePricingService, DeliveryAssignmentService deliveryAssignmentService) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.fraudDetectionService = fraudDetectionService;
        this.surgePricingService = surgePricingService;
        this.deliveryAssignmentService = deliveryAssignmentService;
    }

    public Order createOrder(CreateOrderRequest request, String userEmail) {
        checkUserRestriction(userEmail);
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found or inactive"));

        List<OrderItem> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CreateOrderRequest.OrderItemRequest requested : request.getItems()) {
            if (requested.getQuantity() < 1 || requested.getQuantity() > 50) {
                throw new IllegalArgumentException("Item quantity must be between 1 and 50");
            }
            MenuItem menuItem = restaurant.getMenuItems().stream()
                    .filter(item -> item.getId() != null && item.getId().equals(requested.getItemId()))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + requested.getItemId()));
            if (!menuItem.isAvailable() || menuItem.getPrice() == null || menuItem.getPrice().signum() <= 0) {
                throw new IllegalArgumentException("Menu item is unavailable: " + menuItem.getName());
            }
            BigDecimal lineTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(requested.getQuantity()));
            subtotal = subtotal.add(lineTotal);
            items.add(new OrderItem(menuItem.getId(), menuItem.getName(), requested.getQuantity(), menuItem.getPrice()));
        }

        Instant now = Instant.now();
        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setRestaurantId(restaurant.getId());
        order.setItems(items);
        order.setSubtotal(subtotal);
        BigDecimal deliveryFee = surgePricingService.calculateFee(restaurant.getId());
        order.setDeliveryFee(deliveryFee);
        order.setTotalAmount(subtotal.add(deliveryFee));
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        order.setCouponCode(request.getCouponCode());

        FraudDetectionService.Assessment assessment = fraudDetectionService.assess(userEmail, request.getCouponCode(), false);
        order.setRiskScore(assessment.score());
        order.setFraudFlagged(assessment.flagged());
        order.setFraudReasons(assessment.reasons());
        order.setFraudReviewStatus(assessment.flagged() ? "PENDING" : "NOT_REQUIRED");
        order.setStatus(assessment.flagged() ? "PENDING_FRAUD_REVIEW" : "PLACED");
        order.setStatusHistory(new ArrayList<>());
        order.getStatusHistory().add(new OrderStatusEvent(order.getStatus(), "Order created", now, userEmail));

        Order saved = orderRepository.save(order);
        if (assessment.flagged()) {
            applyTemporaryRestriction(userEmail, "Automatic fraud risk threshold exceeded", 30);
        } else {
            // Assignment is best-effort: the order remains valid if no partner is currently available.
            try {
                deliveryAssignmentService.assign(saved.getId(), restaurant.getLatitude(), restaurant.getLongitude());
            } catch (IllegalStateException noPartnerAvailable) {
                saved.setDeliveryAssignmentStatus("WAITING_FOR_PARTNER");
                saved = orderRepository.save(saved);
            }
        }
        return saved;
    }

    public List<Order> getMyOrders(String userEmail) {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(userEmail);
    }

    public Order getMyOrder(String orderId, String userEmail) {
        return orderRepository.findByIdAndUserEmail(orderId, userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    public Order cancelOrder(String orderId, String userEmail) {
        checkUserRestriction(userEmail);
        Order order = getMyOrder(orderId, userEmail);
        if (!"PLACED".equals(order.getStatus())) {
            throw new IllegalStateException("Only orders with PLACED status can be cancelled");
        }
        FraudDetectionService.Assessment assessment = fraudDetectionService.assess(userEmail, null, true);
        Instant now = Instant.now();
        if (assessment.flagged()) {
            order.setRiskScore(Math.max(order.getRiskScore(), assessment.score()));
            order.setFraudFlagged(true);
            order.setFraudReasons(assessment.reasons());
            order.setFraudReviewStatus("PENDING");
            order.setStatus("PENDING_FRAUD_REVIEW");
            applyTemporaryRestriction(userEmail, "Repeated suspicious cancellations", 30);
        } else {
            order.setStatus("CANCELLED");
            order.setCancelledAt(now);
        }
        order.setUpdatedAt(now);
        if (order.getStatusHistory() == null) order.setStatusHistory(new ArrayList<>());
        order.getStatusHistory().add(new OrderStatusEvent(order.getStatus(), "Cancellation requested by customer", now, userEmail));
        return orderRepository.save(order);
    }

    private void checkUserRestriction(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalStateException("User account not found"));
        if (!user.isRestricted()) return;
        Instant until = user.getRestrictedUntil();
        if (until == null || Instant.now().isBefore(until)) {
            throw new IllegalStateException("Your account is temporarily restricted");
        }
        user.setRestricted(false);
        user.setRestrictedUntil(null);
        user.setRestrictionReason(null);
        userRepository.save(user);
    }

    private void applyTemporaryRestriction(String email, String reason, long minutes) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalStateException("User account not found"));
        user.setRestricted(true);
        user.setRestrictedUntil(Instant.now().plus(Duration.ofMinutes(minutes)));
        user.setRestrictionReason(reason);
        userRepository.save(user);
    }
}
