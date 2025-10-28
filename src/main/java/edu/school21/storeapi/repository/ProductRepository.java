package edu.school21.storeapi.repository;

import edu.school21.storeapi.models.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findOneByImageId(UUID imageId);
}
