package net.youssfi.billingservice.dto;

import net.youssfi.billingservice.model.Customer;

import java.util.Date;
import java.util.List;

public record BillResponse(Long id, Date billingDate, Long customerId, Customer customer,
                           List<BillItemResponse> productItems, double total) { }
