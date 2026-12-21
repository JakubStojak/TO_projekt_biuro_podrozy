package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.Contract;

import java.util.Optional;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<Contract, UUID> {
    boolean existsByContractNumber(String contractNumber);
    boolean existsByVacationId(UUID vacationId);
    Optional<Contract> findByVacationId(UUID vacationId);
}
