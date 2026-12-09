package pl.edu.agh.to.travelagency.frontend.model;

import java.math.BigDecimal;
import java.util.List;

public record ContractDto (
   String contractNumber,
   String vacationType,
   String client,
   List<String> participants,
   BigDecimal totalAmount
) {}
