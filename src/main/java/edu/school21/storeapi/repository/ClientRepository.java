package edu.school21.storeapi.repository;

import edu.school21.storeapi.models.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
