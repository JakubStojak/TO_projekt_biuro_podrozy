package pl.edu.agh.to.travelagency.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.*;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class ManagementService {
    private final TravelAgencyRepository agencyRepo;
    private final PersonRepository personRepo;
    private final ClientRepository clientRepo;
    private final TravelServiceRepository serviceRepo;
    private final VacationRepository vacationRepo;
    private final PriceListItemRepository priceRepo;
    private final ContractRepository contractRepo;
    private final ContractServiceManager contractServiceManager;

    public ManagementService(TravelAgencyRepository agencyRepo, PersonRepository personRepo,
                             ClientRepository clientRepo, TravelServiceRepository serviceRepo,
                             VacationRepository vacationRepo, PriceListItemRepository priceRepo,
                             ContractRepository contractRepo, ContractServiceManager contractServiceManager) {
        this.agencyRepo = agencyRepo;
        this.personRepo = personRepo;
        this.clientRepo = clientRepo;
        this.serviceRepo = serviceRepo;
        this.vacationRepo = vacationRepo;
        this.priceRepo = priceRepo;
        this.contractRepo = contractRepo;
        this.contractServiceManager = contractServiceManager;
    }

    @Transactional
    public AgencyDto updateAgency(UUID id, AgencyRequest req) {
        TravelAgency agency = agencyRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono biura: " + id));
        if (req.taxId() != null && !req.taxId().equals(agency.getTaxId())) {
            agencyRepo.findByTaxId(req.taxId()).ifPresent(other -> {
                throw new IllegalStateException("Biuro z NIP " + req.taxId() + " już istnieje");
            });
            agency.setTaxId(req.taxId());
        }
        if (req.name() != null) agency.setName(req.name());
        if (req.email() != null) agency.setEmail(req.email());
        if (req.phone() != null) agency.setPhone(req.phone());
        if (req.address() != null) agency.setAddress(req.address());
        return DtoMapper.toDto(agencyRepo.save(agency));
    }

    @Transactional
    public PersonDto updatePerson(UUID id, PersonRequest req) {
        Person person = personRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono osoby: " + id));
        if (req.personalId() != null && !req.personalId().equals(person.getPersonalId())) {
            personRepo.findByPersonalId(req.personalId()).ifPresent(other -> {
                throw new IllegalStateException("Osoba z PESEL " + req.personalId() + " już istnieje");
            });
            person.setPersonalId(req.personalId());
        }
        if (req.firstName() != null) person.setFirstName(req.firstName());
        if (req.lastName() != null) person.setLastName(req.lastName());
        if (req.dateOfBirth() != null) person.setDateOfBirth(req.dateOfBirth());
        return DtoMapper.toDto(personRepo.save(person));
    }

    @Transactional
    public ClientDto createClient(ClientRequest req) {
        Objects.requireNonNull(req.personId(), "personId jest wymagane");
        Person person = personRepo.findById(req.personId())
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono osoby: " + req.personId()));
        if (person.getClientProfile() != null || clientRepo.existsById(person.getId())) {
            throw new IllegalStateException("Ta osoba jest już klientem");
        }
        Client client = new Client(person, nullToEmpty(req.email()), nullToEmpty(req.phone()), nullToEmpty(req.address()));
        return DtoMapper.toDto(clientRepo.save(client));
    }

    @Transactional
    public ClientDto updateClient(UUID id, ClientRequest req) {
        Client client = clientRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono klienta: " + id));
        if (req.email() != null) client.setEmail(req.email());
        if (req.phone() != null) client.setPhone(req.phone());
        if (req.address() != null) client.setAddress(req.address());
        return DtoMapper.toDto(clientRepo.save(client));
    }

    @Transactional
    public TravelService updateService(UUID id, ServiceRequest req) {
        TravelService service = serviceRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono usługi: " + id));
        if (req.name() != null) service.setName(req.name());
        if (req.description() != null) service.setDescription(req.description());
        if (req.category() != null) service.setCategory(req.category());
        if (req.dedicatedVacationType() != null) service.setDedicatedVacationType(req.dedicatedVacationType());
        if (req.serviceProvider() != null) service.setServiceProvider(req.serviceProvider());
        if (req.serviceOption() != null) service.setServiceOption(req.serviceOption());
        return serviceRepo.save(service);
    }

    @Transactional(readOnly = true)
    public List<VacationDto> getVacations() {
        return vacationRepo.findAll().stream()
                .map(v -> DtoMapper.toDto(v, contractRepo.findByVacationId(v.getId())
                        .map(Contract::getContractNumber).orElse(null)))
                .toList();
    }

    @Transactional
    public VacationDto createVacation(VacationRequest req) {
        Objects.requireNonNull(req.type(), "type jest wymagany");
        validateDates(req.startDate(), req.endDate());
        Vacation vacation = switch (req.type()) {
            case ALL_INCLUSIVE -> new AllInclusiveVacation(req.offeringName(), req.location(), req.startDate(), req.endDate());
            case CRUISE_SHIP -> new CruiseShipVacation(req.offeringName(), req.location(), req.startDate(), req.endDate(),
                    req.passengerWalletLimit() != null ? req.passengerWalletLimit() : CruiseShipVacation.DEFAULT_WALLET_LIMIT);
            case DYNAMIC_PACKAGING -> new DynamicPackagingVacation(req.offeringName(), req.location(), req.startDate(), req.endDate());
        };
        return DtoMapper.toDto(vacationRepo.save(vacation), null);
    }

    @Transactional
    public VacationDto updateVacation(UUID id, VacationRequest req) {
        Vacation vacation = vacationRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono wypoczynku: " + id));
        if (req.type() != null && req.type() != vacation.getVacationType()) {
            throw new IllegalArgumentException("Nie można zmienić typu wypoczynku");
        }
        LocalDate start = req.startDate() != null ? req.startDate() : vacation.getStartDate();
        LocalDate end = req.endDate() != null ? req.endDate() : vacation.getEndDate();
        validateDates(start, end);
        vacation.setStartDate(start);
        vacation.setEndDate(end);
        if (req.offeringName() != null) vacation.setOfferingName(req.offeringName());
        if (req.location() != null) vacation.setLocation(req.location());

        Contract contract = contractRepo.findByVacationId(id).orElse(null);
        if (req.passengerWalletLimit() != null) {
            if (!(vacation instanceof CruiseShipVacation cruise)) {
                throw new IllegalArgumentException("Portfel pasażera jest tylko na wycieczkowcu");
            }
            cruise.setPassengerWalletLimit(req.passengerWalletLimit());
        }
        Vacation saved = vacationRepo.save(vacation);
        // zmiana portfela zmienia kwotę do zapłaty
        if (contract != null && req.passengerWalletLimit() != null) {
            contractServiceManager.recalculateContractPayments(contract.getId());
        }
        return DtoMapper.toDto(saved, contract != null ? contract.getContractNumber() : null);
    }

    @Transactional
    public void deleteVacation(UUID id) {
        if (!vacationRepo.existsById(id)) {
            throw new NoSuchElementException("Nie znaleziono wypoczynku: " + id);
        }
        if (contractRepo.existsByVacationId(id)) {
            throw new IllegalStateException("Wypoczynek jest użyty w umowie - najpierw usuń umowę");
        }
        vacationRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<PriceDetailsDto> getPriceDetails() {
        return priceRepo.findAll().stream().map(DtoMapper::toDto).toList();
    }

    @Transactional
    public PriceDetailsDto createPrice(PriceRequest req) {
        Objects.requireNonNull(req.agencyId(), "agencyId jest wymagane");
        Objects.requireNonNull(req.serviceId(), "serviceId jest wymagane");
        Objects.requireNonNull(req.vacationType(), "vacationType jest wymagany");
        TravelAgency agency = agencyRepo.findById(req.agencyId())
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono biura: " + req.agencyId()));
        TravelService service = serviceRepo.findById(req.serviceId())
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono usługi: " + req.serviceId()));
        validateDates(req.validFrom(), req.validTo());
        boolean overlaps = priceRepo.findByTravelAgencyIdAndServiceIdAndVacationType(agency.getId(), service.getId(), req.vacationType())
                .stream().anyMatch(p -> periodsOverlap(p.getValidFrom(), p.getValidTo(), req.validFrom(), req.validTo()));
        if (overlaps) {
            throw new IllegalStateException("Ta usługa ma już cenę w tym okresie - edytuj istniejącą pozycję cennika");
        }
        BigDecimal unitPrice = req.unitPrice() != null ? req.unitPrice() : BigDecimal.ZERO;
        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Cena nie może być ujemna");
        }

        ServiceAvailability availability;
        int dailyLimit;
        if (service.getServiceOption() != null) {
            ServiceOption.ServiceRule rule = service.getServiceOption().ruleFor(req.vacationType());
            availability = rule.availability();
            dailyLimit = rule.includedDailyLimit();
        } else {
            availability = req.availability() != null ? req.availability() : ServiceAvailability.PAID;
            dailyLimit = req.includedDailyLimit() != null ? req.includedDailyLimit() : 0;
        }

        PriceListItem item = new PriceListItem(agency, service, req.vacationType(), unitPrice,
                availability == ServiceAvailability.INCLUDED, req.validFrom(), req.validTo(), availability, dailyLimit);
        contractServiceManager.validatePriceListItem(item);
        return DtoMapper.toDto(priceRepo.save(item));
    }

    @Transactional
    public PriceDetailsDto updatePrice(UUID id, PriceRequest req) {
        PriceListItem item = priceRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono pozycji cennika: " + id));
        if (req.unitPrice() != null) {
            if (req.unitPrice().signum() < 0) {
                throw new IllegalArgumentException("Cena nie może być ujemna");
            }
            item.setUnitPrice(req.unitPrice());
        }
        LocalDate from = req.validFrom() != null ? req.validFrom() : item.getValidFrom();
        LocalDate to = req.validTo() != null ? req.validTo() : item.getValidTo();
        validateDates(from, to);
        item.setValidFrom(from);
        item.setValidTo(to);
        return DtoMapper.toDto(priceRepo.save(item));
    }

    @Transactional
    public void deletePrice(UUID id) {
        if (!priceRepo.existsById(id)) {
            throw new NoSuchElementException("Nie znaleziono pozycji cennika: " + id);
        }
        priceRepo.deleteById(id);
    }

    private static void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException("Data końca nie może być przed datą początku");
        }
    }

    private static boolean periodsOverlap(LocalDate from1, LocalDate to1, LocalDate from2, LocalDate to2) {
        boolean startsBeforeOtherEnds = from1 == null || to2 == null || !from1.isAfter(to2);
        boolean endsAfterOtherStarts = to1 == null || from2 == null || !to1.isBefore(from2);
        return startsBeforeOtherEnds && endsAfterOtherStarts;
    }

    private static String nullToEmpty(String s) {
        return s != null ? s : "";
    }
}
