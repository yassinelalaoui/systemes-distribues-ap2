package net.youssfi.billingservice.dto;

import java.util.List;

public record CreateBillRequest(Long customerId, List<BillItemRequest> items) { }
