package pl.edu.agh.to.travelagency.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.ContractRepository;
import pl.edu.agh.to.travelagency.repository.ContractServiceItemRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ContractOrderService {
    private final ContractRepository contractRepo;
    private final ContractServiceItemRepository itemRepo;
    private final ContractServiceManager contractServiceManager;

    public ContractOrderService(ContractRepository contractRepo, ContractServiceItemRepository itemRepo,
                                ContractServiceManager contractServiceManager) {
        this.contractRepo = contractRepo;
        this.itemRepo = itemRepo;
        this.contractServiceManager = contractServiceManager;
    }

    public List<ServiceOptionDto> getServiceOptions(VacationType vacationType) {
        Objects.requireNonNull(vacationType, "vacationType jest wymagany");
        return ServiceOption.availableFor(vacationType).stream()
                .map(o -> {
                    ServiceOption.ServiceRule rule = o.ruleFor(vacationType);
                    return new ServiceOptionDto(o, o.getDisplayName(), o.getCategory(), rule.availability(),
                            rule.includedDailyLimit(), o.providerFor(vacationType), o.isExternalFor(vacationType));
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AvailableServiceDto> getAvailableServices(UUID contractId) {
        VacationType type = findContract(contractId).getVacation().getVacationType();
        return contractServiceManager.getAvailablePriceListItems(contractId).stream()
                .filter(p -> p.getService() != null)
                .map(p -> new AvailableServiceDto(p.getId(), p.getService().getId(), p.getService().getName(),
                        p.getService().getCategory(), p.getAvailability(), p.getIncludedDailyLimit(), p.getUnitPrice(),
                        p.getService().providerFor(type), isExternal(p.getService(), type)))
                .sorted(Comparator.comparing(AvailableServiceDto::name))
                .toList();
    }

    @Transactional(readOnly = true)
    public ContractDetailsDto getDetails(UUID contractId) {
        return toDetails(findContract(contractId));
    }

    @Transactional
    public ContractDetailsDto orderService(UUID contractId, ServiceOrderRequest req) {
        Objects.requireNonNull(req.serviceId(), "serviceId jest wymagane");
        Vacation vacation = findContract(contractId).getVacation();
        LocalDate date = req.serviceDate();
        if (date != null && (date.isBefore(vacation.getStartDate()) || date.isAfter(vacation.getEndDate()))) {
            throw new IllegalArgumentException("Data usługi musi mieścić się w terminie wypoczynku");
        }
        contractServiceManager.addServiceToContract(contractId, req.serviceId(), req.quantity(), date);
        return getDetails(contractId);
    }

    @Transactional
    public ContractDetailsDto cancelService(UUID contractId, UUID itemId) {
        contractServiceManager.removeServiceFromContract(contractId, itemId);
        return getDetails(contractId);
    }

    static boolean isExternal(TravelService service, VacationType type) {
        if (service.getServiceOption() != null) {
            return service.getServiceOption().isExternalFor(type);
        }
        ServiceProvider provider = service.getServiceProvider();
        return type == VacationType.DYNAMIC_PACKAGING
                || provider == ServiceProvider.AIRLINE
                || provider == ServiceProvider.INSURER
                || provider == ServiceProvider.CAR_RENTAL
                || provider == ServiceProvider.LOCAL_TOUR_COMPANY;
    }

    private ContractDetailsDto toDetails(Contract c) {
        Vacation v = c.getVacation();
        VacationType type = v.getVacationType();
        List<OrderedServiceDto> services = itemRepo.findByContractId(c.getId()).stream()
                .sorted(Comparator.comparing(ContractServiceItem::getServiceDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(i -> new OrderedServiceDto(i.getId(), i.getService().getId(), i.getService().getName(),
                        i.getService().getCategory(), i.getService().providerFor(type), i.getQuantity(),
                        i.getServiceDate(), i.isExtraPaid(), orZero(i.getRecordedPrice()),
                        i.getWalletCoveredAmount(), i.getOutOfPocketAmount()))
                .toList();

        BigDecimal walletLimit = v.getPassengerWalletLimit();
        BigDecimal walletUsed = services.stream().map(OrderedServiceDto::walletCovered).reduce(BigDecimal.ZERO, BigDecimal::add);
        PaymentDue pay = c.getPaymentDue();
        return new ContractDetailsDto(
                c.getId(), c.getContractNumber(), type, v.getOfferingName(), v.getLocation(),
                v.getStartDate(), v.getEndDate(),
                c.getClient().getPerson().getFullName(), c.getTravelAgency().getName(),
                c.getParticipants().stream().map(Person::getFullName).sorted().toList(),
                c.getStatus(), services,
                pay != null ? pay.getBaseAmount() : BigDecimal.ZERO,
                pay != null ? pay.getExtraServicesAmount() : BigDecimal.ZERO,
                walletLimit, walletUsed, walletLimit.subtract(walletUsed).max(BigDecimal.ZERO),
                pay != null ? orZero(pay.getTotalAmount()) : BigDecimal.ZERO,
                pay != null ? orZero(pay.getPaidAmount()) : BigDecimal.ZERO,
                pay != null ? pay.getPaymentStatus() : null
        );
    }

    private Contract findContract(UUID id) {
        return contractRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono umowy: " + id));
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
