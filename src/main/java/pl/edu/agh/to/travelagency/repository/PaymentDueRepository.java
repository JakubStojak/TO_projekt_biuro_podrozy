package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.PaymentDue;

import java.util.Optional;
import java.util.UUID;

public interface PaymentDueRepository extends JpaRepository<PaymentDue, UUID> {

    Optional<PaymentDue> findByContractId(UUID contractId);
}