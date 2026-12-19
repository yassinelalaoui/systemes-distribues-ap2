package net.youssfi.billingservice.feign;

import lombok.Getter;
import net.youssfi.billingservice.model.Customer;
import net.youssfi.billingservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@FeignClient(name = "customer-service")
public interface CustomerRestClient {
    Logger LOG = LoggerFactory.getLogger(CustomerRestClient.class);

    @GetMapping("/api/customers/{id}")
    @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")
    Customer getCustomerById(@PathVariable Long id);

    @GetMapping("/api/customers")
    PagedModel<Customer> getAllCustomers();

    default Customer getDefaultCustomer(Long id, Throwable exception) {
        LOG.warn("customer-service indisponible; réponse de secours pour le client {}", id, exception);
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName("Client non disponible");
        customer.setEmail("indisponible@example.invalid");
        return customer;
    }

}
