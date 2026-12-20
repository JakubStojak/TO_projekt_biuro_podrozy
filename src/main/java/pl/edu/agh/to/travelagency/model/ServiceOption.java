package pl.edu.agh.to.travelagency.model;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public enum ServiceOption {
    FLIGHT(
            "Samolot",
            "Transport",
            ServiceProvider.AIRLINE,
            ServiceRule.included(),
            ServiceRule.optional(),
            ServiceRule.optional()
    ),
    ACCOMMODATION(
            "Pokój w hotelu lub kabina",
            "Zakwaterowanie",
            ServiceProvider.HOTEL,
            ServiceProvider.SHIP,
            ServiceRule.included(),
            ServiceRule.included(),
            ServiceRule.optional()
    ),
    MEALS(
            "Posiłki",
            "Wyżywienie",
            ServiceProvider.RESTAURANT,
            ServiceRule.included(),
            ServiceRule.included(),
            ServiceRule.optional()
    ),
    SNACKS(
            "Przekąski",
            "Wyżywienie",
            ServiceProvider.RESTAURANT,
            ServiceRule.included(),
            ServiceRule.includedDaily(2),
            ServiceRule.notApplicable()
    ),
    DRINKS(
            "Drinki",
            "Wyżywienie",
            ServiceProvider.RESTAURANT,
            ServiceRule.included(),
            ServiceRule.includedDaily(3),
            ServiceRule.notApplicable()
    ),
    FITNESS(
            "Fitness",
            "SPA i rekreacja",
            ServiceProvider.SPA,
            ServiceRule.included(),
            ServiceRule.paid(),
            ServiceRule.notApplicable()
    ),
    MASSAGE(
            "Masaż",
            "SPA i rekreacja",
            ServiceProvider.SPA,
            ServiceRule.paid(),
            ServiceRule.paid(),
            ServiceRule.notApplicable()
    ),
    POOL_BEACH(
            "Basen/plaża",
            "Rekreacja",
            ServiceProvider.HOTEL,
            ServiceProvider.SHIP,
            ServiceRule.included(),
            ServiceRule.included(),
            ServiceRule.notApplicable()
    ),
    EXCURSIONS(
            "Wycieczki",
            "Atrakcje",
            ServiceProvider.LOCAL_TOUR_COMPANY,
            ServiceRule.paid(),
            ServiceRule.paid(),
            ServiceRule.optional()
    ),
    SHOP(
            "Sklep na statku lub w hotelu",
            "Zakupy",
            ServiceProvider.HOTEL,
            ServiceProvider.SHIP,
            ServiceRule.paid(),
            ServiceRule.paid(),
            ServiceRule.notApplicable()
    ),
    BASIC_INSURANCE(
            "Ubezpieczenie podstawowe",
            "Ubezpieczenie",
            ServiceProvider.INSURER,
            ServiceRule.included(),
            ServiceRule.included(),
            ServiceRule.optional()
    ),
    PASSENGER_WALLET(
            "Portfel pasażera",
            "Finanse",
            ServiceProvider.SHIP,
            ServiceRule.notApplicable(),
            ServiceRule.included(),
            ServiceRule.notApplicable()
    ),
    CAR_RENTAL(
            "Wypożyczenie samochodu",
            "Transport",
            ServiceProvider.CAR_RENTAL,
            ServiceRule.notApplicable(),
            ServiceRule.notApplicable(),
            ServiceRule.optional()
    );

    private final String displayName;
    private final String category;
    private final ServiceProvider defaultProvider;
    private final ServiceProvider cruiseProvider;
    private final ServiceRule allInclusiveRule;
    private final ServiceRule cruiseShipRule;
    private final ServiceRule dynamicPackagingRule;

    ServiceOption(String displayName, String category, ServiceProvider provider,
                  ServiceRule allInclusiveRule, ServiceRule cruiseShipRule, ServiceRule dynamicPackagingRule) {
        this(displayName, category, provider, provider, allInclusiveRule, cruiseShipRule, dynamicPackagingRule);
    }

    ServiceOption(String displayName, String category, ServiceProvider defaultProvider, ServiceProvider cruiseProvider,
                  ServiceRule allInclusiveRule, ServiceRule cruiseShipRule, ServiceRule dynamicPackagingRule) {
        this.displayName = displayName;
        this.category = category;
        this.defaultProvider = defaultProvider;
        this.cruiseProvider = cruiseProvider;
        this.allInclusiveRule = allInclusiveRule;
        this.cruiseShipRule = cruiseShipRule;
        this.dynamicPackagingRule = dynamicPackagingRule;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCategory() {
        return category;
    }

    public ServiceProvider getDefaultProvider() {
        return defaultProvider;
    }

    public ServiceProvider providerFor(VacationType vacationType) {
        Objects.requireNonNull(vacationType, "vacationType cannot be null");
        return vacationType == VacationType.CRUISE_SHIP ? cruiseProvider : defaultProvider;
    }

    public ServiceRule ruleFor(VacationType vacationType) {
        Objects.requireNonNull(vacationType, "vacationType cannot be null");
        return switch (vacationType) {
            case ALL_INCLUSIVE -> allInclusiveRule;
            case CRUISE_SHIP -> cruiseShipRule;
            case DYNAMIC_PACKAGING -> dynamicPackagingRule;
        };
    }

    public boolean isApplicableFor(VacationType vacationType) {
        return ruleFor(vacationType).isOrderable();
    }

    public boolean isExternalFor(VacationType vacationType) {
        if (!isApplicableFor(vacationType)) {
            return false;
        }
        if (vacationType == VacationType.DYNAMIC_PACKAGING) {
            return true;
        }
        ServiceProvider provider = providerFor(vacationType);
        return provider == ServiceProvider.AIRLINE
                || provider == ServiceProvider.INSURER
                || provider == ServiceProvider.CAR_RENTAL
                || provider == ServiceProvider.LOCAL_TOUR_COMPANY;
    }

    public static List<ServiceOption> availableFor(VacationType vacationType) {
        return Arrays.stream(values())
                .filter(option -> option.isApplicableFor(vacationType))
                .toList();
    }

    public record ServiceRule(ServiceAvailability availability, int includedDailyLimit) {
        public ServiceRule {
            Objects.requireNonNull(availability, "availability cannot be null");
            if (includedDailyLimit < 0) {
                throw new IllegalArgumentException("includedDailyLimit cannot be negative");
            }
            if (includedDailyLimit > 0 && availability != ServiceAvailability.INCLUDED) {
                throw new IllegalArgumentException("includedDailyLimit is only valid for INCLUDED availability");
            }
        }

        public static ServiceRule included() {
            return new ServiceRule(ServiceAvailability.INCLUDED, 0);
        }

        public static ServiceRule includedDaily(int dailyLimit) {
            return new ServiceRule(ServiceAvailability.INCLUDED, dailyLimit);
        }

        public static ServiceRule paid() {
            return new ServiceRule(ServiceAvailability.PAID, 0);
        }

        public static ServiceRule optional() {
            return new ServiceRule(ServiceAvailability.OPTIONAL, 0);
        }

        public static ServiceRule notApplicable() {
            return new ServiceRule(ServiceAvailability.NOT_APPLICABLE, 0);
        }

        public boolean isOrderable() {
            return availability != ServiceAvailability.NOT_APPLICABLE;
        }
    }
}
