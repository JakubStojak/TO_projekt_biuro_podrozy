package pl.edu.agh.to.travelagency.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.*;
import pl.edu.agh.to.travelagency.model.vacation.*;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DataInitializer {
    private static final Map<ServiceOption, BigDecimal> DEFAULT_PRICES = Map.ofEntries(
            Map.entry(ServiceOption.FLIGHT, new BigDecimal("800.00")),
            Map.entry(ServiceOption.ACCOMMODATION, new BigDecimal("1500.00")),
            Map.entry(ServiceOption.MEALS, new BigDecimal("400.00")),
            Map.entry(ServiceOption.SNACKS, new BigDecimal("20.00")),
            Map.entry(ServiceOption.DRINKS, new BigDecimal("30.00")),
            Map.entry(ServiceOption.FITNESS, new BigDecimal("50.00")),
            Map.entry(ServiceOption.MASSAGE, new BigDecimal("250.00")),
            Map.entry(ServiceOption.POOL_BEACH, new BigDecimal("100.00")),
            Map.entry(ServiceOption.EXCURSIONS, new BigDecimal("300.00")),
            Map.entry(ServiceOption.SHOP, new BigDecimal("150.00")),
            Map.entry(ServiceOption.BASIC_INSURANCE, new BigDecimal("120.00")),
            Map.entry(ServiceOption.PASSENGER_WALLET, CruiseShipVacation.DEFAULT_WALLET_LIMIT),
            Map.entry(ServiceOption.CAR_RENTAL, new BigDecimal("350.00"))
    );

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

        Map<ServiceOption, TravelService> servicesByOption = seedServiceMatrix(agency);
        TravelService trip = servicesByOption.get(ServiceOption.EXCURSIONS);

        Contract contract = new Contract(client, agency, "UM/2026/01", vac, LocalDate.now());
        contract.getParticipants().addAll(List.of(jan, anna));
        contract = contractRepo.save(contract);
        contractServiceRepo.save(new ContractServiceItem(contract, trip, 1, true, new BigDecimal("300.00"), LocalDate.of(2026, 7, 3)));
        paymentRepo.save(new PaymentDue(contract, new BigDecimal("3500.00"), new BigDecimal("300.00"), BigDecimal.ZERO, LocalDate.now().plusDays(14), "UNPAID"));
    }

    private Map<ServiceOption, TravelService> seedServiceMatrix(TravelAgency agency) {
        LocalDate validFrom = LocalDate.now();
        LocalDate validTo = validFrom.plusYears(1);
        Map<ServiceOption, TravelService> services = new EnumMap<>(ServiceOption.class);

        for (ServiceOption option : ServiceOption.values()) {
            TravelService service = serviceRepo.save(new TravelService(
                    option.getDisplayName(),
                    option.getDisplayName(),
                    option.getCategory(),
                    null,
                    option.getDefaultProvider(),
                    option
            ));
            services.put(option, service);

            for (VacationType vacationType : VacationType.values()) {
                ServiceOption.ServiceRule rule = option.ruleFor(vacationType);
                boolean included = rule.availability() == ServiceAvailability.INCLUDED;
                BigDecimal unitPrice = resolveUnitPrice(option, rule);
                priceRepo.save(new PriceListItem(
                        agency,
                        service,
                        vacationType,
                        unitPrice,
                        included,
                        validFrom,
                        validTo,
                        rule.availability(),
                        rule.includedDailyLimit()
                ));
            }
        }
        return services;
    }

    private BigDecimal resolveUnitPrice(ServiceOption option, ServiceOption.ServiceRule rule) {
        if (rule.availability() == ServiceAvailability.NOT_APPLICABLE) {
            return BigDecimal.ZERO;
        }
        if (rule.availability() == ServiceAvailability.INCLUDED && rule.includedDailyLimit() <= 0
                && option != ServiceOption.PASSENGER_WALLET) {
            return BigDecimal.ZERO;
        }
        return DEFAULT_PRICES.getOrDefault(option, BigDecimal.ZERO);
    }
}