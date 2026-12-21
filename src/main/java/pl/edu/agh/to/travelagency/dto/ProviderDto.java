package pl.edu.agh.to.travelagency.dto;

import pl.edu.agh.to.travelagency.model.ServiceProvider;

public record ProviderDto(ServiceProvider provider, String displayName, int orders) {}
