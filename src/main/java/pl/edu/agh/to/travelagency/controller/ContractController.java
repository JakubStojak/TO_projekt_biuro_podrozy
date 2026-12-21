package pl.edu.agh.to.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.service.ContractManagementService;
import pl.edu.agh.to.travelagency.service.ContractOrderService;

import java.util.List;
import java.util.UUID;

// tworzenie i edycja umów
@RestController
@RequestMapping("api/contracts")
public class ContractController {
    private final ContractManagementService contractService;
    private final ContractOrderService orderService;

    public ContractController(ContractManagementService contractService, ContractOrderService orderService) {
        this.contractService = contractService;
        this.orderService = orderService;
    }

    @GetMapping("summary")
    public List<ContractSummaryDto> getSummaries() {
        return contractService.getSummaries();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractSummaryDto addContract(@RequestBody ContractRequest req) {
        return contractService.createContract(req);
    }

    @PutMapping("{id}")
    public ContractSummaryDto updateContract(@PathVariable UUID id, @RequestBody ContractUpdateRequest req) {
        return contractService.updateContract(id, req);
    }

    @GetMapping("{id}")
    public ContractDetailsDto getDetails(@PathVariable UUID id) {
        return orderService.getDetails(id);
    }

    @GetMapping("{id}/available-services")
    public List<AvailableServiceDto> getAvailableServices(@PathVariable UUID id) {
        return orderService.getAvailableServices(id);
    }

    @PostMapping("{id}/services")
    public ContractDetailsDto orderService(@PathVariable UUID id, @RequestBody ServiceOrderRequest req) {
        return orderService.orderService(id, req);
    }

    @DeleteMapping("{id}/services/{itemId}")
    public ContractDetailsDto cancelService(@PathVariable UUID id, @PathVariable UUID itemId) {
        return orderService.cancelService(id, itemId);
    }
}

