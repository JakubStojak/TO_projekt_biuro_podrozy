package pl.edu.agh.to.travelagency.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.edu.agh.to.travelagency.model.*;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ContractServiceManager {
    private final ContractRepository contractRepo;
    private final TravelServiceRepository serviceRepo;
    private final PriceListItemRepository priceRepo;
    private final ContractServiceItemRepository contractServiceRepo;
    private final PaymentDueRepository paymentRepo;

    public ContractServiceManager(ContractRepository contractRepo,
                                  TravelServiceRepository serviceRepo,
                                  PriceListItemRepository priceRepo,
                                  ContractServiceItemRepository contractServiceRepo,
                                  PaymentDueRepository paymentRepo) {
        this.contractRepo = contractRepo;
        this.serviceRepo = serviceRepo;
        this.priceRepo = priceRepo;
        this.contractServiceRepo = contractServiceRepo;
        this.paymentRepo = paymentRepo;
    }

    public List<PriceListItem> getAvailablePriceListItems(UUID contractId) {
        Contract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new NoSuchElementException("Contract not found: " + contractId));
        return priceRepo.findByTravelAgencyIdAndVacationType(
                        contract.getTravelAgency().getId(),
                        contract.getVacation().getVacationType()
                ).stream()
                .filter(PriceListItem::isOrderable)
                .toList();
    }

    @Transactional
    public ContractServiceItem addServiceToContract(UUID contractId, UUID serviceId, int quantity, LocalDate serviceDate) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        Contract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new NoSuchElementException("Contract not found: " + contractId));
        TravelService service = serviceRepo.findById(serviceId)
                .orElseThrow(() -> new NoSuchElementException("Service not found: " + serviceId));
        VacationType vacationType = contract.getVacation().getVacationType();

        PriceListItem priceItem = priceRepo.findByTravelAgencyIdAndServiceIdAndVacationType(
                        contract.getTravelAgency().getId(), serviceId, vacationType
                ).stream()
                .filter(p -> p.isApplicableOn(serviceDate))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No valid price list item for service " + service.getName() + " and vacation type " + vacationType));

        if (priceItem.getIncludedDailyLimit() > 0 && serviceDate == null) {
            throw new IllegalArgumentException("Service date is required for services with a daily included limit");
        }

        List<ContractServiceItem> existingItems = contractServiceRepo.findByContractId(contractId);
        int alreadyOrderedSameDay = existingItems.stream()
                .filter(item -> Objects.equals(item.getService().getId(), serviceId))
                .filter(item -> Objects.equals(item.getServiceDate(), serviceDate))
                .mapToInt(ContractServiceItem::getQuantity)
                .sum();

        int participantCount = Math.max(1, contract.getParticipants().size());
        ItemPricing pricing = calculatePricing(priceItem, quantity, alreadyOrderedSameDay, participantCount);
        ContractServiceItem newItem = new ContractServiceItem(
                contract,
                service,
                quantity,
                pricing.extraPaid(),
                pricing.recordedPrice(),
                serviceDate
        );
        newItem = contractServiceRepo.save(newItem);

        List<ContractServiceItem> updatedItems = new ArrayList<>(existingItems);
        updatedItems.add(newItem);
        PaymentDue paymentDue = paymentRepo.findByContractId(contractId).orElse(contract.getPaymentDue());
        applyPassengerWalletAndRecalculate(contract, updatedItems, paymentDue);
        contractServiceRepo.saveAll(updatedItems);
        if (paymentDue != null) {
            paymentRepo.save(paymentDue);
        }
        return newItem;
    }

    @Transactional
    public void removeServiceFromContract(UUID contractId, UUID itemId) {
        Contract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new NoSuchElementException("Contract not found: " + contractId));
        List<ContractServiceItem> items = new ArrayList<>(contractServiceRepo.findByContractId(contractId));
        ContractServiceItem toRemove = items.stream()
                .filter(item -> Objects.equals(item.getId(), itemId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Contract service item not found: " + itemId));

        items.remove(toRemove);
        validateContractServices(contract.getVacation(), items);

        contractServiceRepo.delete(toRemove);
        PaymentDue paymentDue = paymentRepo.findByContractId(contractId).orElse(contract.getPaymentDue());
        applyPassengerWalletAndRecalculate(contract, items, paymentDue);
        contractServiceRepo.saveAll(items);
        if (paymentDue != null) {
            paymentRepo.save(paymentDue);
        }
    }

    @Transactional
    public WalletSummary recalculateContractPayments(UUID contractId) {
        Contract contract = contractRepo.findById(contractId)
                .orElseThrow(() -> new NoSuchElementException("Contract not found: " + contractId));
        List<ContractServiceItem> items = contractServiceRepo.findByContractId(contractId);
        PaymentDue paymentDue = paymentRepo.findByContractId(contractId).orElse(contract.getPaymentDue());
        WalletSummary summary = applyPassengerWalletAndRecalculate(contract, items, paymentDue);
        contractServiceRepo.saveAll(items);
        if (paymentDue != null) {
            paymentRepo.save(paymentDue);
        }
        return summary;
    }

    public void validatePriceListItem(PriceListItem priceItem) {
        Objects.requireNonNull(priceItem, "priceItem cannot be null");
        Objects.requireNonNull(priceItem.getService(), "service cannot be null");
        Objects.requireNonNull(priceItem.getVacationType(), "vacationType cannot be null");
        Objects.requireNonNull(priceItem.getAvailability(), "availability cannot be null");

        ServiceOption option = priceItem.getService().getServiceOption();
        if (option != null) {
            ServiceOption.ServiceRule expected = option.ruleFor(priceItem.getVacationType());
            if (priceItem.getAvailability() != expected.availability()
                    || priceItem.getIncludedDailyLimit() != expected.includedDailyLimit()) {
                throw new IllegalStateException(
                        "PriceListItem for " + option + " / " + priceItem.getVacationType()
                                + " does not match matrix rule " + expected);
            }
        }
    }

    public ItemPricing calculatePricing(PriceListItem priceItem, int quantity, int alreadyOrderedSameDay) {
        return calculatePricing(priceItem, quantity, alreadyOrderedSameDay, 1);
    }

    public ItemPricing calculatePricing(PriceListItem priceItem, int quantity, int alreadyOrderedSameDay, int participantCount) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (alreadyOrderedSameDay < 0) {
            throw new IllegalArgumentException("alreadyOrderedSameDay cannot be negative");
        }
        if (participantCount <= 0) {
            throw new IllegalArgumentException("participantCount must be greater than zero");
        }
        validatePriceListItem(priceItem);

        if (!priceItem.isOrderable()) {
            throw new IllegalArgumentException(
                    "Service " + priceItem.getService().getName()
                            + " is not applicable for vacation type " + priceItem.getVacationType());
        }

        BigDecimal unitPrice = priceItem.getUnitPrice() != null ? priceItem.getUnitPrice() : BigDecimal.ZERO;
        return switch (priceItem.getAvailability()) {
            case INCLUDED -> {
                int dailyLimit = priceItem.getIncludedDailyLimit();
                if (dailyLimit <= 0) {
                    yield new ItemPricing(0, BigDecimal.ZERO, false);
                }
                int totalDailyLimit = dailyLimit * participantCount;
                int freeRemaining = Math.max(0, totalDailyLimit - alreadyOrderedSameDay);
                int chargeableQuantity = Math.max(0, quantity - freeRemaining);
                BigDecimal recordedPrice = unitPrice.multiply(BigDecimal.valueOf(chargeableQuantity));
                yield new ItemPricing(chargeableQuantity, recordedPrice, chargeableQuantity > 0);
            }
            case PAID, OPTIONAL -> new ItemPricing(
                    quantity,
                    unitPrice.multiply(BigDecimal.valueOf(quantity)),
                    true
            );
            case NOT_APPLICABLE -> throw new IllegalArgumentException("Service is not applicable");
        };
    }

    public void validateContractServices(Vacation vacation, Collection<ContractServiceItem> items) {
        Objects.requireNonNull(vacation, "vacation cannot be null");
        if (vacation.requiresAtLeastOneService() && (items == null || items.isEmpty())) {
            throw new IllegalStateException("Dynamic packaging vacation requires at least one ordered service");
        }
        if (items == null) {
            return;
        }
        VacationType vacationType = vacation.getVacationType();
        for (ContractServiceItem item : items) {
            ServiceOption option = item.getService().getServiceOption();
            if (option != null && !option.isApplicableFor(vacationType)) {
                throw new IllegalStateException(
                        "Service " + option + " is not applicable for vacation type " + vacationType);
            }
        }
    }

    public WalletSummary applyPassengerWalletAndRecalculate(Contract contract,
                                                            List<ContractServiceItem> items,
                                                            PaymentDue paymentDue) {
        Objects.requireNonNull(contract, "contract cannot be null");
        BigDecimal walletLimit = contract.getVacation().getPassengerWalletLimit();
        BigDecimal remaining = walletLimit;
        BigDecimal grossExtra = BigDecimal.ZERO;

        List<ContractServiceItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator
                .comparing(ContractServiceItem::getServiceDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ContractServiceItem::getId, Comparator.nullsLast(Comparator.naturalOrder())));

        for (ContractServiceItem item : sorted) {
            BigDecimal price = item.getRecordedPrice() != null ? item.getRecordedPrice() : BigDecimal.ZERO;
            if (!item.isExtraPaid() || price.compareTo(BigDecimal.ZERO) <= 0) {
                item.setWalletCoveredAmount(BigDecimal.ZERO);
                continue;
            }
            grossExtra = grossExtra.add(price);
            BigDecimal covered = price.min(remaining).max(BigDecimal.ZERO);
            item.setWalletCoveredAmount(covered);
            remaining = remaining.subtract(covered);
        }

        BigDecimal walletUsed = walletLimit.subtract(remaining).max(BigDecimal.ZERO);
        BigDecimal outOfPocketExtra = grossExtra.subtract(walletUsed).max(BigDecimal.ZERO);

        if (paymentDue != null) {
            paymentDue.updateExtraServices(grossExtra, walletUsed);
        }

        return new WalletSummary(walletLimit, walletUsed, remaining, grossExtra, outOfPocketExtra);
    }

    public record ItemPricing(int chargeableQuantity, BigDecimal recordedPrice, boolean extraPaid) {}

    public record WalletSummary(BigDecimal walletLimit,
                                BigDecimal walletUsed,
                                BigDecimal walletRemaining,
                                BigDecimal grossExtraAmount,
                                BigDecimal outOfPocketExtraAmount) {}
}
