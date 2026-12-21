package pl.edu.agh.to.travelagency.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.agh.to.travelagency.dto.ServiceOptionDto;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.service.ContractOrderService;

import java.util.List;

@RestController
@RequestMapping("api/service-options")
public class ServiceOptionController {
    private final ContractOrderService orderService;

    public ServiceOptionController(ContractOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<ServiceOptionDto> getOptions(@RequestParam VacationType vacationType) {
        return orderService.getServiceOptions(vacationType);
    }
}
