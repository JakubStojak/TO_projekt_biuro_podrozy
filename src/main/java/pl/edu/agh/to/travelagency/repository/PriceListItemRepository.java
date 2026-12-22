package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.PriceListItem;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.util.List;
import java.util.UUID;

public interface PriceListItemRepository extends JpaRepository<PriceListItem, UUID> {

    List<PriceListItem> findByTravelAgencyIdAndVacationType(UUID travelAgencyId, VacationType vacationType);

    List<PriceListItem> findByTravelAgencyIdAndServiceIdAndVacationType(UUID travelAgencyId, UUID serviceId, VacationType vacationType);
}