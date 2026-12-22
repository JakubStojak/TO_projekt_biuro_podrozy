package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.time.LocalDate;

// "kto - co zamówił - na kiedy"; includedInPackage = usługa w cenie pakietu (np. lot w All Inclusive)
public record ProviderOrderDto(String contractNumber, String client, int participants, String service, int quantity,
                               LocalDate dateFrom, LocalDate dateTo, String location, VacationType vacationType,
                               boolean includedInPackage) {}
