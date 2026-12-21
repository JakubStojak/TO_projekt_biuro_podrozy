package pl.edu.agh.to.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.TravelService;
import pl.edu.agh.to.travelagency.service.ManagementService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api")
public class ManagementController {
    private final ManagementService managementService;

    public ManagementController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @PutMapping("agencies/{id}")
    public AgencyDto updateAgency(@PathVariable UUID id, @RequestBody AgencyRequest req) {
        return managementService.updateAgency(id, req);
    }

    @PutMapping("persons/{id}")
    public PersonDto updatePerson(@PathVariable UUID id, @RequestBody PersonRequest req) {
        return managementService.updatePerson(id, req);
    }

    @PostMapping("clients")
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto addClient(@RequestBody ClientRequest req) {
        return managementService.createClient(req);
    }

    @PutMapping("clients/{id}")
    public ClientDto updateClient(@PathVariable UUID id, @RequestBody ClientRequest req) {
        return managementService.updateClient(id, req);
    }

    @PutMapping("services/{id}")
    public TravelService updateService(@PathVariable UUID id, @RequestBody ServiceRequest req) {
        return managementService.updateService(id, req);
    }

    @GetMapping("vacations")
    public List<VacationDto> getVacations() {
        return managementService.getVacations();
    }

    @PostMapping("vacations")
    @ResponseStatus(HttpStatus.CREATED)
    public VacationDto addVacation(@RequestBody VacationRequest req) {
        return managementService.createVacation(req);
    }

    @PutMapping("vacations/{id}")
    public VacationDto updateVacation(@PathVariable UUID id, @RequestBody VacationRequest req) {
        return managementService.updateVacation(id, req);
    }

    @DeleteMapping("vacations/{id}")
    public void deleteVacation(@PathVariable UUID id) {
        managementService.deleteVacation(id);
    }

    @GetMapping("prices/details")
    public List<PriceDetailsDto> getPriceDetails() {
        return managementService.getPriceDetails();
    }

    @PostMapping("prices")
    @ResponseStatus(HttpStatus.CREATED)
    public PriceDetailsDto addPrice(@RequestBody PriceRequest req) {
        return managementService.createPrice(req);
    }

    @PutMapping("prices/{id}")
    public PriceDetailsDto updatePrice(@PathVariable UUID id, @RequestBody PriceRequest req) {
        return managementService.updatePrice(id, req);
    }

    @DeleteMapping("prices/{id}")
    public void deletePrice(@PathVariable UUID id) {
        managementService.deletePrice(id);
    }
}
