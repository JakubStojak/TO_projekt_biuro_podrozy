package pl.edu.agh.to.travelagency.service;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.Contract;
import pl.edu.agh.to.travelagency.model.PaymentDue;
import pl.edu.agh.to.travelagency.model.PriceListItem;
import pl.edu.agh.to.travelagency.model.TravelAgency;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;

import java.math.BigDecimal;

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
                c.getParticipants().stream().map(Person::getFullName).sorted().toList(),
                c.getSigningDate(),
                c.getStatus(),
                pay != null ? pay.getTotalAmount() : BigDecimal.ZERO,
                pay != null && pay.getPaidAmount() != null ? pay.getPaidAmount() : BigDecimal.ZERO,
                pay != null ? pay.getPaymentStatus() : null
        );
    }
}
