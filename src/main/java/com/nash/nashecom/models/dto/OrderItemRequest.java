package com.nash.nashecom.models.dto;

public record OrderItemRequest(
        int productId,
        int quantity
) {
}
