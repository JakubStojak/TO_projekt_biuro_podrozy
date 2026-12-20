package pl.edu.agh.to.travelagency.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.*;
import pl.edu.agh.to.travelagency.model.vacation.*;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {
    private final TravelAgencyRepository agencyRepo;
    private final PersonRepository personRepo;
    private final ClientRepository clientRepo;
    private final VacationRepository vacationRepo;
    private final TravelServiceRepository serviceRepo;
    private final PriceListItemRepository priceRepo;
    private final ContractRepository contractRepo;
    private final ContractServiceItemRepository contractServiceRepo;
    private final PaymentDueRepository paymentRepo;

    public DataInitializer(TravelAgencyRepository agencyRepo, PersonRepository personRepo, ClientRepository clientRepo,
                           VacationRepository vacationRepo, TravelServiceRepository serviceRepo, PriceListItemRepository priceRepo,
                           ContractRepository contractRepo, ContractServiceItemRepository contractServiceRepo, PaymentDueRepository paymentRepo) {
        this.agencyRepo = agencyRepo;
        this.personRepo = personRepo;
        this.clientRepo = clientRepo;
        this.vacationRepo = vacationRepo;
        this.serviceRepo = serviceRepo;
        this.priceRepo = priceRepo;
        this.contractRepo = contractRepo;
        this.contractServiceRepo = contractServiceRepo;
        this.paymentRepo = paymentRepo;
    }

    @PostConstruct
    private void init() {
        if (contractRepo.count() > 0) return;
        TravelAgency agency = agencyRepo.save(new TravelAgency("1234567890", "SunTravel", "a@b.pl", "123456789", "Krakow"));
        Person jan = personRepo.save(new Person("90010112345", "Jan", "Kowalski", LocalDate.of(1990, 1, 1)));
        Person anna = personRepo.save(new Person("92020254321", "Anna", "Kowalska", LocalDate.of(1992, 2, 2)));
        Client client = clientRepo.save(new Client(jan, "jan@o2.pl", "500600700", "Krakow"));
        Vacation vac = vacationRepo.save(new AllInclusiveVacation("Grecja", "Kreta", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 10)));
        TravelService trip = serviceRepo.save(new TravelService("Wycieczka", "Zwiedzanie", "Atrakcje", VacationType.ALL_INCLUSIVE));
        priceRepo.save(new PriceListItem(agency, trip, VacationType.ALL_INCLUSIVE, new BigDecimal("300"), false, LocalDate.now(), LocalDate.now().plusYears(1)));
        Contract contract = new Contract(client, agency, "UM/2026/01", vac, LocalDate.now());
        contract.getParticipants().addAll(List.of(jan, anna));
        contract = contractRepo.save(contract);
        contractServiceRepo.save(new ContractServiceItem(contract, trip, 1, true, new BigDecimal("300")));
        paymentRepo.save(new PaymentDue(contract, new BigDecimal("3500"), new BigDecimal("300"), BigDecimal.ZERO, LocalDate.now().plusDays(14), "UNPAID"));
    }
}