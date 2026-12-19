package net.youssfi.billingservice.repository;

import net.youssfi.billingservice.entities.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

@RepositoryRestResource(exported = false)
public interface BillRepository  extends JpaRepository<Bill, Long> {
    List<Bill> findByCustomerId(Long customerId);
}
