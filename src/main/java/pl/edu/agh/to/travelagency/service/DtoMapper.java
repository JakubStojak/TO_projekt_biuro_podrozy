package pl.edu.agh.to.travelagency.service;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {}

    public static AgencyDto toDto(TravelAgency a) {
        return new AgencyDto(a.getId(), a.getTaxId(), a.getName(), a.getEmail(), a.getPhone(), a.getAddress());
    }

    public static PersonDto toDto(Person p) {
        return new PersonDto(p.getId(), p.getPersonalId(), p.getFirstName(), p.getLastName(), p.getDateOfBirth());
    }

    public static ClientDto toDto(Client c) {
        return new ClientDto(c.getId(), c.getPerson().getFullName(), c.getEmail(), c.getPhone(), c.getAddress());
    }

    public static VacationDto toDto(Vacation v, String contractNumber) {
        return new VacationDto(v.getId(), v.getVacationType(), v.getOfferingName(), v.getLocation(),
                v.getStartDate(), v.getEndDate(), v.getPassengerWalletLimit(), contractNumber);
    }

    public static PriceDto toPrice(PriceListItem p) {
        return new PriceDto(p.getId(), p.getTravelAgency().getName(),
                p.getService() != null ? p.getService().getName() : null,
                p.getVacationType(), p.getUnitPrice(), p.isIncludedInPackage());
    }

    public static PriceDetailsDto toDto(PriceListItem p) {
        return new PriceDetailsDto(
                p.getId(),
                p.getTravelAgency().getId(),
                p.getTravelAgency().getName(),
                p.getService() != null ? p.getService().getId() : null,
                p.getService() != null ? p.getService().getName() : null,
                p.getVacationType(),
                p.getAvailability(),
                p.getIncludedDailyLimit(),
                p.getUnitPrice(),
                p.isIncludedInPackage(),
                p.getValidFrom(),
                p.getValidTo()
        );
    }

    public static PaymentDto toPayment(PaymentDue p) {
        return new PaymentDto(p.getId(), p.getContract().getContractNumber(), p.getTotalAmount(),
                p.getPaidAmount(), p.getDueDate(), p.getPaymentStatus());
    }

    public static AccountingEntryDto toEntry(PaymentDue p, LocalDate today) {
        Contract c = p.getContract();
        return new AccountingEntryDto(
                c.getId(), c.getContractNumber(), c.getClient().getPerson().getFullName(),
                c.getVacation().getVacationType(),
                p.getBaseAmount(), p.getExtraServicesAmount(), p.getWalletCoveredAmount(),
                p.getTotalAmount(), p.getPaidAmount(), p.getRemainingAmount(),
                p.getDueDate(), p.getPaymentStatus(), p.isOverdue(today)
        );
    }

    public static ContractOutputDto toOutput(Contract c) {
        PaymentDue pay = c.getPaymentDue();
        return new ContractOutputDto(c.getContractNumber(), c.getVacation().getVacationType(),
                c.getClient().getPerson().getFullName(), participantNames(c),
                pay != null ? pay.getTotalAmount() : BigDecimal.ZERO);
    }

    public static ContractSummaryDto toSummary(Contract c) {
        Vacation v = c.getVacation();
        PaymentDue pay = c.getPaymentDue();
        return new ContractSummaryDto(
                c.getId(),
                c.getContractNumber(),
                v.getVacationType(),
                v.getOfferingName(),
                v.getLocation(),
                v.getStartDate(),
                v.getEndDate(),
                c.getClient().getId(),
                c.getClient().getPerson().getFullName(),
                c.getTravelAgency().getName(),
                participantNames(c),
                c.getSigningDate(),
                c.getStatus(),
                pay != null ? pay.getTotalAmount() : BigDecimal.ZERO,
                pay != null ? pay.getPaidAmount() : BigDecimal.ZERO,
                pay != null ? pay.getPaymentStatus() : null
        );
    }

    public static ContractDetailsDto toDetails(Contract c, List<ContractServiceItem> items) {
        Vacation v = c.getVacation();
        VacationType type = v.getVacationType();
        List<OrderedServiceDto> services = items.stream()
                .sorted(Comparator.comparing(ContractServiceItem::getServiceDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(i -> new OrderedServiceDto(i.getId(), i.getService().getId(), i.getService().getName(),
                        i.getService().getCategory(), i.getService().providerFor(type), i.getQuantity(),
                        i.getServiceDate(), i.isExtraPaid(),
                        i.getRecordedPrice() != null ? i.getRecordedPrice() : BigDecimal.ZERO,
                        i.getWalletCoveredAmount(), i.getOutOfPocketAmount()))
                .toList();

        BigDecimal walletLimit = v.getPassengerWalletLimit();
        BigDecimal walletUsed = services.stream().map(OrderedServiceDto::walletCovered).reduce(BigDecimal.ZERO, BigDecimal::add);
        PaymentDue pay = c.getPaymentDue();
        return new ContractDetailsDto(
                c.getId(), c.getContractNumber(), type, v.getOfferingName(), v.getLocation(),
                v.getStartDate(), v.getEndDate(),
                c.getClient().getPerson().getFullName(), c.getTravelAgency().getName(),
                participantNames(c), c.getStatus(), services,
                pay != null ? pay.getBaseAmount() : BigDecimal.ZERO,
                pay != null ? pay.getExtraServicesAmount() : BigDecimal.ZERO,
                walletLimit, walletUsed, walletLimit.subtract(walletUsed).max(BigDecimal.ZERO),
                pay != null ? pay.getTotalAmount() : BigDecimal.ZERO,
                pay != null ? pay.getPaidAmount() : BigDecimal.ZERO,
                pay != null ? pay.getPaymentStatus() : null
        );
    }

    private static List<String> participantNames(Contract c) {
        return c.getParticipants().stream().map(Person::getFullName).sorted().toList();
    }
}
