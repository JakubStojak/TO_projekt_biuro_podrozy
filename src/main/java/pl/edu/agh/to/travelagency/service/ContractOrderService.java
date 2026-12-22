package pl.edu.agh.to.travelagency.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.ContractRepository;
import pl.edu.agh.to.travelagency.repository.ContractServiceItemRepository;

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
                        p.getService().providerFor(type), p.getService().isExternalFor(type)))
                .sorted(Comparator.comparing(AvailableServiceDto::name))
                .toList();
    }

    @Transactional(readOnly = true)
    public ContractDetailsDto getDetails(UUID contractId) {
        Contract contract = findContract(contractId);
        return DtoMapper.toDetails(contract, itemRepo.findByContractId(contract.getId()));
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

    private Contract findContract(UUID id) {
        return contractRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nie znaleziono umowy: " + id));
    }
}
