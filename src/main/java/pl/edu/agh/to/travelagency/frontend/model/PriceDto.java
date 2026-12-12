package pl.edu.agh.to.travelagency.frontend.model;

import java.math.BigDecimal;
import java.util.UUID;

public record PriceDto (
        UUID id,
        String agency,
        String service,
        String type,
        BigDecimal price,
        boolean includedInPackage
){
}
