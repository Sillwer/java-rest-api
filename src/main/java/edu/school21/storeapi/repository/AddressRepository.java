package edu.school21.storeapi.repository;

import edu.school21.storeapi.models.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
