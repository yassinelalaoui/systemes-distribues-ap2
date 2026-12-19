package net.youssfi.billingservice.feign;

import net.youssfi.billingservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@FeignClient(name = "inventory-service")
public interface ProductRestClient {
    Logger LOG = LoggerFactory.getLogger(ProductRestClient.class);

    @GetMapping("/api/products/{id}")
    @CircuitBreaker(name = "inventoryService", fallbackMethod = "getDefaultProduct")
    Product getProductById(@PathVariable String id);
    @GetMapping("/api/products")
    PagedModel<Product> getAllProducts();

    default Product getDefaultProduct(String id, Throwable exception) {
        LOG.warn("inventory-service indisponible; réponse de secours pour le produit {}", id, exception);
        Product product = new Product();
        product.setId(id);
        product.setName("Produit non disponible");
        return product;
    }
}
