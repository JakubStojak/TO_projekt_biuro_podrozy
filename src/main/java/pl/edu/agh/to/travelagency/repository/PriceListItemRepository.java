package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.PriceListItem;

import java.util.UUID;

public interface PriceListItemRepository extends JpaRepository<PriceListItem, UUID> {
}