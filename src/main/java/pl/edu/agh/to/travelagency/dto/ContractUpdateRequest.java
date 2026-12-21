package pl.edu.agh.to.travelagency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ContractUpdateRequest(String contractNumber, LocalDate signingDate, String status,
                                    List<UUID> participantIds, BigDecimal baseAmount, LocalDate dueDate) {}
