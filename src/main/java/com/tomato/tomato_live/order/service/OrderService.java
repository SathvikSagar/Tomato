package com.tomato.tomato_live.order.service;

import java.math.BigDecimal;
import org.springframework.context.ApplicationEventPublisher;
import com.tomato.tomato_live.dispatch.event.OrderReadyEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.tomato.tomato_live.payment.entity.Payment;
import com.tomato.tomato_live.payment.enums.PaymentStatus;
import com.tomato.tomato_live.payment.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.repository.UserRepository;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.customer.repository.CustomerRepository;
import com.tomato.tomato_live.menu.entity.MenuItem;
import com.tomato.tomato_live.menu.repository.MenuItemRepository;
import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.CreateOrderResponse;
import com.tomato.tomato_live.order.dto.OrderItemRequest;
import com.tomato.tomato_live.order.entity.IdempotencyKey;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.IdempotencyKeyRepository;
import com.tomato.tomato_live.order.repository.OrderItemRepository;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;

@Service
public class OrderService {

    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final OrderRequestHasher orderRequestHasher;
    private final PaymentRepository paymentRepository;
    private final ApplicationEventPublisher eventPublisher;
    public OrderService(
            CustomerRepository customerRepository,
            RestaurantRepository restaurantRepository,
            MenuItemRepository menuItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            IdempotencyKeyRepository idempotencyKeyRepository,
            OrderRequestHasher orderRequestHasher,
            PaymentRepository paymentRepository,
            ApplicationEventPublisher eventPublisher) {

        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.orderRequestHasher = orderRequestHasher;
        this.paymentRepository = paymentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CreateOrderResponse createOrder(
            CreateOrderRequest request, String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid Idempotency-Key");
        }

        CustomUserDetails principal =
                (CustomUserDetails) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        Long userId = principal.getUser().getId();

        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer profile not found"));

        String requestHash = orderRequestHasher.hash(request);

        int inserted = idempotencyKeyRepository.insertIfAbsent(
                userId, idempotencyKey, requestHash);

        IdempotencyKey savedKey = idempotencyKeyRepository
                .findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Could not process idempotency key"));

        if (inserted == 0) {
            if (!savedKey.getRequestHash().equals(requestHash)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key already used with different request");
            }

            Order existingOrder = savedKey.getOrder();

            if (existingOrder == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Order creation is still processing");
            }

            return toResponse(existingOrder);
        }

        Restaurant restaurant = restaurantRepository
                .findById(request.restaurantId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Restaurant not found"));

        if (!Boolean.TRUE.equals(restaurant.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Restaurant is not active");
        }

        Set<Long> seenMenuItemIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new java.util.ArrayList<>();

        Order order = new Order();
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setDeliveryAddress(request.deliveryAddress());
        order.setDeliveryLatitude(request.deliveryLatitude());
        order.setDeliveryLongitude(request.deliveryLongitude());

        for (OrderItemRequest itemRequest : request.items()) {

            if (!seenMenuItemIds.add(itemRequest.menuItemId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate menu item IDs are not allowed");
            }

            MenuItem menuItem = menuItemRepository
                    .findByIdAndRestaurantId(
                            itemRequest.menuItemId(), request.restaurantId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Menu item not found"));

            if (!Boolean.TRUE.equals(menuItem.getAvailable())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Menu item is unavailable: " + menuItem.getName());
            }

            BigDecimal itemTotal = menuItem.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            total = total.add(itemTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setItemNameSnapshot(menuItem.getName());
            orderItem.setUnitPriceSnapshot(menuItem.getPrice());
            orderItem.setQuantity(itemRequest.quantity());

            orderItems.add(orderItem);
        }

        order.setTotal(total);

        Order savedOrder = orderRepository.save(order);
        Payment payment = new Payment();

        payment.setOrder(savedOrder);
        payment.setAmount(savedOrder.getTotal());
        payment.setStatus(PaymentStatus.PENDING);

        paymentRepository.save(payment);
        orderItemRepository.saveAll(orderItems);

        savedKey.setOrder(savedOrder);
        idempotencyKeyRepository.save(savedKey);

        return toResponse(savedOrder);
    }

    private CreateOrderResponse toResponse(Order order) {
        return new CreateOrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotal(),
                order.getCreatedAt());
    }
    @Transactional
    public CreateOrderResponse acceptOrder(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        CustomUserDetails principal =
                (CustomUserDetails) SecurityContextHolder.getContext()
                        .getAuthentication().getPrincipal();

        Long userId = principal.getUser().getId();

        if (!order.getRestaurant().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot accept this order");
        }

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Order is not available for acceptance");
        }

        order.setStatus(OrderStatus.ACCEPTED);

        return toResponse(orderRepository.save(order));
    }
    @Transactional
    public CreateOrderResponse markOrderReady(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        CustomUserDetails principal =
                (CustomUserDetails) SecurityContextHolder.getContext()
                        .getAuthentication().getPrincipal();

        Long userId = principal.getUser().getId();

        if (!order.getRestaurant().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot update this order");
        }

        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only accepted orders can be marked ready");
        }

        order.setStatus(OrderStatus.READY);

        Order savedOrder = orderRepository.save(order);

        eventPublisher.publishEvent(
            new OrderReadyEvent(
                savedOrder.getId(),
                savedOrder.getDeliveryLatitude(),
                savedOrder.getDeliveryLongitude()
            )
        );

        return toResponse(savedOrder);
    }
}