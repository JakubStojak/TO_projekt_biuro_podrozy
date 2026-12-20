package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.person.Client;

import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {
}
