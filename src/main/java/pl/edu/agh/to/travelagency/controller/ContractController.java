package pl.edu.agh.to.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.travelagency.dto.ContractRequest;
import pl.edu.agh.to.travelagency.dto.ContractSummaryDto;
import pl.edu.agh.to.travelagency.dto.ContractUpdateRequest;
import pl.edu.agh.to.travelagency.service.ContractManagementService;

import java.util.List;
import java.util.UUID;

// tworzenie i edycja umów
@RestController
@RequestMapping("api/contracts")
public class ContractController {
    private final ContractManagementService contractService;

    public ContractController(ContractManagementService contractService) {
        this.contractService = contractService;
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
}
