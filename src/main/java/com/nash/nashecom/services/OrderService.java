package com.nash.nashecom.services;

import com.nash.nashecom.models.Order;
import com.nash.nashecom.models.OrderItem;
import com.nash.nashecom.models.Product;
import com.nash.nashecom.models.dto.OrderItemRequest;
import com.nash.nashecom.models.dto.OrderItemResponse;
import com.nash.nashecom.models.dto.OrderRequest;
import com.nash.nashecom.models.dto.OrderResponse;
import com.nash.nashecom.repos.OrderRepository;
import com.nash.nashecom.repos.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;

    public OrderResponse placeOrder(OrderRequest orderRequest) {

        Order order = new Order();
        String orderId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setStatus("ORDER_PLACED");
        order.setOrderDate(LocalDate.now());
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemRequest itemsRequest : orderRequest.items()) {
            Product product = productRepository.findById(itemsRequest.productId())
                    .orElseThrow(() -> new RuntimeException("Product Not Found"));

            product.setStockQuantity(product.getStockQuantity() - itemsRequest.quantity());
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemsRequest.quantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemsRequest.quantity())))
                    .order(order)
                    .build();

            orderItems.add(orderItem);

        }
        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);


        List<OrderItemResponse> orderItemResponseList = new ArrayList<>();

        for (OrderItem orderItem : order.getOrderItems()) {
            OrderItemResponse orderItemResponse = new OrderItemResponse(
                    orderItem.getProduct().getName(),
                    orderItem.getQuantity(),
                    orderItem.getTotalPrice()
            );

            orderItemResponseList.add(orderItemResponse);
        }

        OrderResponse orderResponse = new OrderResponse(
                savedOrder.getOrderId(),
                savedOrder.getCustomerName(),
                savedOrder.getEmail(),
                savedOrder.getStatus(),
                savedOrder.getOrderDate(),
                orderItemResponseList
        );


//        Order order = new Order();
//        String orderId = "ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
//        order.setOrderId(orderId);
//        order.setCustomerName(orderRequest.customerName());
//        order.setEmail(orderRequest.email());
//        order.setStatus("PLACED");
//        order.setOrderDate(LocalDate.now());
//        List<OrderItem> orderItems = new ArrayList<>();
//        for (OrderItemRequest itemsRequest : orderRequest.items()) {
//            Product product = productRepository.findById(itemsRequest.productId())
//                    .orElseThrow(() -> new RuntimeException("Product Not Found"));
//
//            product.setStockQuantity(product.getStockQuantity() - itemsRequest.quantity());
//            productRepository.save(product);
//
//            OrderItem orderItem = OrderItem.builder()
//                    .product(product)
//                    .quantity(itemsRequest.quantity())
//                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemsRequest.quantity())))
//                    .order(order)
//                    .build();
//
//            orderItems.add(orderItem);
//        }
//
//        order.setOrderItems(orderItems);
//        Order savedOrder = orderRepository.save(order);
//
//        List<OrderItemResponse> itemResponses = new ArrayList<>();
//
//        for(OrderItem item : order.getOrderItems())
//        {
//            OrderItemResponse orderItemResponse = new OrderItemResponse(
//                    item.getProduct().getName(),
//                    item.getQuantity(),
//                    item.getTotalPrice()
//            );
//            itemResponses.add(orderItemResponse);
//        }
//
//        OrderResponse orderResponse = new OrderResponse(
//                savedOrder.getOrderId(),
//                savedOrder.getCustomerName(),
//                savedOrder.getEmail(),
//                savedOrder.getStatus(),
//                savedOrder.getOrderDate(),
//                itemResponses
//        );
//
        return orderResponse;
    }

    public List<OrderResponse> getAllOrderResponses() {
        return null;

    }
}
