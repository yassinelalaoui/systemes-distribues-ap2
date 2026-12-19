package net.youssfi.billingservice.dto;

import net.youssfi.billingservice.model.Product;

public record BillItemResponse(Long id, String productId, Product product, int quantity,
                               double unitPrice, double total) { }
