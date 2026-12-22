package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.math.BigDecimal;
import java.util.List;

public record ContractOutputDto(String contractNumber, VacationType vacationType, String client, List<String> participants, BigDecimal totalAmount) {}
