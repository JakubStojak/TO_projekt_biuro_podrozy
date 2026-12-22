package pl.edu.agh.to.travelagency.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.agh.to.travelagency.dto.ProviderDto;
import pl.edu.agh.to.travelagency.dto.ProviderOrderDto;
import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.service.ProviderOrderService;

import java.util.List;

@RestController
@RequestMapping("api/providers")
public class ProviderController {
    private final ProviderOrderService providerOrderService;

    public ProviderController(ProviderOrderService providerOrderService) {
        this.providerOrderService = providerOrderService;
    }

    @GetMapping
    public List<ProviderDto> getProviders() {
        return providerOrderService.getProviders();
    }

    // np. GET /api/providers/AIRLINE/orders - dostawca może otworzyć tylko swoją listę
    @GetMapping("{provider}/orders")
    public List<ProviderOrderDto> getOrders(@PathVariable ServiceProvider provider) {
        return providerOrderService.getOrders(provider);
    }
}
