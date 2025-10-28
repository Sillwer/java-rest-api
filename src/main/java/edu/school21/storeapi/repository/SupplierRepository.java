package edu.school21.storeapi.repository;

import edu.school21.storeapi.models.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}
