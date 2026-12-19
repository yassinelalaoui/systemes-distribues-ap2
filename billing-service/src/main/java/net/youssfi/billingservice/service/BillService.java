package net.youssfi.billingservice.service;

import net.youssfi.billingservice.dto.BillItemRequest;
import net.youssfi.billingservice.dto.BillItemResponse;
import net.youssfi.billingservice.dto.BillResponse;
import net.youssfi.billingservice.dto.CreateBillRequest;
import net.youssfi.billingservice.entities.Bill;
import net.youssfi.billingservice.entities.ProductItem;
import net.youssfi.billingservice.feign.CustomerRestClient;
import net.youssfi.billingservice.feign.ProductRestClient;
import net.youssfi.billingservice.model.Customer;
import net.youssfi.billingservice.model.Product;
import net.youssfi.billingservice.repository.BillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class BillService {
    private final BillRepository billRepository;
    private final CustomerRestClient customerClient;
    private final ProductRestClient productClient;

    public BillService(BillRepository billRepository, CustomerRestClient customerClient,
                       ProductRestClient productClient) {
        this.billRepository = billRepository;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    public BillResponse create(CreateBillRequest request) {
        if (request.customerId() == null || request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le client et au moins un produit sont obligatoires");
        }
        Customer customer = findCustomer(request.customerId());
        Bill bill = Bill.builder().billingDate(new Date()).customerId(customer.getId()).build();
        for (BillItemRequest item : request.items()) {
            if (item.quantity() < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être positive");
            Product product = findProduct(item.productId());
            bill.getProductItems().add(ProductItem.builder()
                    .bill(bill)
                    .productId(product.getId())
                    .quantity(item.quantity())
                    .unitPrice(product.getPrice())
                    .product(product)
                    .build());
        }
        Bill saved = billRepository.save(bill);
        return toResponse(saved, customer);
    }

    @Transactional(readOnly = true)
    public BillResponse findById(Long id) {
        Bill bill = billRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable : " + id));
        return toResponse(bill, findCustomer(bill.getCustomerId()));
    }

    @Transactional(readOnly = true)
    public List<BillResponse> findAll() {
        return billRepository.findAll().stream()
                .map(bill -> toResponse(bill, findCustomer(bill.getCustomerId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> findByCustomer(Long customerId) {
        Customer customer = findCustomer(customerId);
        return billRepository.findByCustomerId(customerId).stream()
                .map(bill -> toResponse(bill, customer))
                .toList();
    }

    public void delete(Long id) {
        Bill bill = billRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable : " + id));
        billRepository.delete(bill);
    }

    private BillResponse toResponse(Bill bill, Customer customer) {
        List<BillItemResponse> items = bill.getProductItems().stream().map(item -> {
            Product product = findProduct(item.getProductId());
            double total = item.getUnitPrice() * item.getQuantity();
            return new BillItemResponse(item.getId(), item.getProductId(), product,
                    item.getQuantity(), item.getUnitPrice(), total);
        }).toList();
        return new BillResponse(bill.getId(), bill.getBillingDate(), bill.getCustomerId(), customer,
                items, items.stream().mapToDouble(BillItemResponse::total).sum());
    }

    private Customer findCustomer(Long customerId) {
        try {
            return customerClient.getCustomerById(customerId);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Impossible de récupérer le client " + customerId + " depuis customer-service", exception);
        }
    }

    private Product findProduct(String productId) {
        try {
            return productClient.getProductById(productId);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Impossible de récupérer le produit " + productId + " depuis inventory-service", exception);
        }
    }
}
