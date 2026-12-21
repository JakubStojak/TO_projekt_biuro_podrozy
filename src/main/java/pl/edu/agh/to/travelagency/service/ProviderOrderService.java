package pl.edu.agh.to.travelagency.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.travelagency.dto.ProviderDto;
import pl.edu.agh.to.travelagency.dto.ProviderOrderDto;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.ContractRepository;
import pl.edu.agh.to.travelagency.repository.ContractServiceItemRepository;

import java.time.LocalDate;
import java.util.*;

@Service
public class ProviderOrderService {
    private final ContractRepository contractRepo;
    private final ContractServiceItemRepository itemRepo;

    public ProviderOrderService(ContractRepository contractRepo, ContractServiceItemRepository itemRepo) {
        this.contractRepo = contractRepo;
        this.itemRepo = itemRepo;
    }

    @Transactional(readOnly = true)
    public List<ProviderDto> getProviders() {
        return Arrays.stream(ServiceProvider.values())
                .map(p -> new ProviderDto(p, p.getDisplayName(), getOrders(p).size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProviderOrderDto> getOrders(ServiceProvider provider) {
        Objects.requireNonNull(provider, "provider jest wymagany");
        List<ProviderOrderDto> orders = new ArrayList<>();
        for (Contract contract : contractRepo.findAll()) {
            orders.addAll(includedInPackage(contract, provider));
        }
        for (ContractServiceItem item : itemRepo.findAll()) {
            Contract contract = item.getContract();
            VacationType type = contract.getVacation().getVacationType();
            TravelService service = item.getService();
            if (service.providerFor(type) == provider && ContractOrderService.isExternal(service, type)) {
                LocalDate from = item.getServiceDate() != null ? item.getServiceDate() : contract.getVacation().getStartDate();
                LocalDate to = item.getServiceDate() != null ? item.getServiceDate() : contract.getVacation().getEndDate();
                orders.add(order(contract, service.getName(), item.getQuantity(), from, to, false));
            }
        }
        orders.sort(Comparator.comparing(ProviderOrderDto::dateFrom).thenComparing(ProviderOrderDto::contractNumber));
        return orders;
    }

    private List<ProviderOrderDto> includedInPackage(Contract contract, ServiceProvider provider) {
        Vacation v = contract.getVacation();
        VacationType type = v.getVacationType();
        int people = Math.max(1, contract.getParticipants().size());
        return Arrays.stream(ServiceOption.values())
                .filter(o -> o.ruleFor(type).availability() == ServiceAvailability.INCLUDED)
                .filter(o -> o.isExternalFor(type) && o.providerFor(type) == provider)
                .map(o -> order(contract, o.getDisplayName(), people, v.getStartDate(), v.getEndDate(), true))
                .toList();
    }

    private static ProviderOrderDto order(Contract c, String service, int quantity,
                                          LocalDate from, LocalDate to, boolean included) {
        Vacation v = c.getVacation();
        return new ProviderOrderDto(c.getContractNumber(), c.getClient().getPerson().getFullName(),
                c.getParticipants().size(), service, quantity, from, to, v.getLocation(), v.getVacationType(), included);
    }
}
