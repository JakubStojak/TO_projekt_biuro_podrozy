package pl.edu.agh.to.travelagency.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.travelagency.dto.ContractRequest;
import pl.edu.agh.to.travelagency.dto.ContractSummaryDto;
import pl.edu.agh.to.travelagency.dto.ContractUpdateRequest;
import pl.edu.agh.to.travelagency.dto.ServiceOrderRequest;
import pl.edu.agh.to.travelagency.model.Contract;
import pl.edu.agh.to.travelagency.model.PaymentDue;
import pl.edu.agh.to.travelagency.model.TravelAgency;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ContractManagementService {
    public static final String DEFAULT_STATUS = "ACTIVE";
    public static final String UNPAID = "UNPAID";

    private final ContractRepository contractRepo;
    private final ClientRepository clientRepo;
    private final TravelAgencyRepository agencyRepo;
    private final VacationRepository vacationRepo;
    private final PersonRepository personRepo;
    private final PaymentDueRepository paymentRepo;
    private final ContractServiceManager contractServiceManager;

    public ContractManagementService(ContractRepository contractRepo, ClientRepository clientRepo,
                                     TravelAgencyRepository agencyRepo, VacationRepository vacationRepo,
                                     PersonRepository personRepo, PaymentDueRepository paymentRepo,
                                     ContractServiceManager contractServiceManager) {
        this.contractRepo = contractRepo;
        this.clientRepo = clientRepo;
        this.agencyRepo = agencyRepo;
        this.vacationRepo = vacationRepo;
        this.personRepo = personRepo;
        this.paymentRepo = paymentRepo;
        this.contractServiceManager = contractServiceManager;
    }

    @Transactional(readOnly = true)
    public List<ContractSummaryDto> getSummaries() {
        return contractRepo.findAll().stream()
                .map(DtoMapper::toSummary)
                .sorted(Comparator.comparing(ContractSummaryDto::contractNumber))
                .toList();
    }

    @Transactional
    public ContractSummaryDto createContract(ContractRequest req) {
        if (req.contractNumber() == null || req.contractNumber().isBlank()) {
            throw new IllegalArgumentException("Numer umowy jest wymagany");
        }
        Objects.requireNonNull(req.clientId(), "clientId jest wymagane");
        Objects.requireNonNull(req.agencyId(), "agencyId jest wymagane");
        Objects.requireNonNull(req.vacationId(), "vacationId jest wymagane");
        if (contractRepo.existsByContractNumber(req.contractNumber())) {
            throw new IllegalStateException("Umowa o numerze " + req.contractNumber() + " już istnieje");
        }
        if (contractRepo.existsByVacationId(req.vacationId())) {
            throw new IllegalStateException("Ten wypoczynek jest już przypisany do innej umowy");
        }

        Client client = clientRepo.findById(req.clientId())
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono klienta: " + req.clientId()));
        TravelAgency agency = agencyRepo.findById(req.agencyId())
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono biura: " + req.agencyId()));
        Vacation vacation = vacationRepo.findById(req.vacationId())
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono wypoczynku: " + req.vacationId()));

        List<ServiceOrderRequest> services = req.services() != null ? req.services() : List.of();
        if (vacation.requiresAtLeastOneService() && services.isEmpty()) {
            throw new IllegalArgumentException("W dynamicznym pakietowaniu trzeba zamówić co najmniej jedną usługę");
        }

        LocalDate signingDate = req.signingDate() != null ? req.signingDate() : LocalDate.now();
        Contract contract = new Contract(client, agency, req.contractNumber(), vacation, signingDate);
        contract.setStatus(req.status() != null ? req.status() : DEFAULT_STATUS);
        contract.getParticipants().addAll(resolveParticipants(client, req.participantIds()));
        contract = contractRepo.save(contract);

        BigDecimal base = req.baseAmount() != null ? req.baseAmount() : BigDecimal.ZERO;
        if (base.signum() < 0) {
            throw new IllegalArgumentException("Kwota bazowa nie może być ujemna");
        }
        LocalDate dueDate = req.dueDate() != null ? req.dueDate() : signingDate.plusDays(14);
        contract.setPaymentDue(paymentRepo.save(new PaymentDue(contract, base, BigDecimal.ZERO, BigDecimal.ZERO, dueDate, UNPAID)));

        for (ServiceOrderRequest order : services) {
            Objects.requireNonNull(order.serviceId(), "serviceId jest wymagane");
            contractServiceManager.addServiceToContract(contract.getId(), order.serviceId(), order.quantity(), order.serviceDate());
        }
        return summaryOf(contract.getId());
    }

    @Transactional
    public ContractSummaryDto updateContract(UUID id, ContractUpdateRequest req) {
        Contract contract = findContract(id);
        if (req.contractNumber() != null && !req.contractNumber().equals(contract.getContractNumber())) {
            if (contractRepo.existsByContractNumber(req.contractNumber())) {
                throw new IllegalStateException("Umowa o numerze " + req.contractNumber() + " już istnieje");
            }
            contract.setContractNumber(req.contractNumber());
        }
        if (req.signingDate() != null) contract.setSigningDate(req.signingDate());
        if (req.status() != null) contract.setStatus(req.status());
        if (req.participantIds() != null) {
            contract.getParticipants().clear();
            contract.getParticipants().addAll(resolveParticipants(contract.getClient(), req.participantIds()));
        }
        contractRepo.save(contract);

        PaymentDue payment = paymentRepo.findByContractId(id).orElse(null);
        if (payment != null) {
            if (req.baseAmount() != null) {
                if (req.baseAmount().signum() < 0) {
                    throw new IllegalArgumentException("Kwota bazowa nie może być ujemna");
                }
                payment.setBaseAmount(req.baseAmount());
            }
            if (req.dueDate() != null) payment.setDueDate(req.dueDate());
            paymentRepo.save(payment);
        }
        contractServiceManager.recalculateContractPayments(id);
        return summaryOf(id);
    }

    private ContractSummaryDto summaryOf(UUID id) {
        return DtoMapper.toSummary(findContract(id));
    }

    private Contract findContract(UUID id) {
        return contractRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono umowy: " + id));
    }

    private Set<Person> resolveParticipants(Client client, List<UUID> participantIds) {
        Set<Person> participants = new HashSet<>();
        participants.add(client.getPerson());
        if (participantIds != null) {
            for (UUID personId : participantIds) {
                participants.add(personRepo.findById(personId)
                        .orElseThrow(() -> new NoSuchElementException("Nie znaleziono osoby: " + personId)));
            }
        }
        return participants;
    }
}
