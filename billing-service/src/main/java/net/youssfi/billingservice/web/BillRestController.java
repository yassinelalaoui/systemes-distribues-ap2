package net.youssfi.billingservice.web;

import net.youssfi.billingservice.dto.BillResponse;
import net.youssfi.billingservice.dto.CreateBillRequest;
import net.youssfi.billingservice.service.BillService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
public class BillRestController {
    private final BillService billService;

    public BillRestController(BillService billService) { this.billService = billService; }

    @GetMapping
    public List<BillResponse> list() { return billService.findAll(); }

    @GetMapping("/{id}")
    public BillResponse get(@PathVariable Long id) { return billService.findById(id); }

    @GetMapping("/customer/{customerId}")
    public List<BillResponse> byCustomer(@PathVariable Long customerId) {
        return billService.findByCustomer(customerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse create(@RequestBody CreateBillRequest request) { return billService.create(request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { billService.delete(id); }
}
