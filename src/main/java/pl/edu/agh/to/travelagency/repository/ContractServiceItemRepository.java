package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.ContractServiceItem;

import java.util.List;
import java.util.UUID;

public interface ContractServiceItemRepository extends JpaRepository<ContractServiceItem, UUID> {

    List<ContractServiceItem> findByContractId(UUID contractId);
}