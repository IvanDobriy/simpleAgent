package com.example.userapi.service;

import com.example.userapi.dto.ServiceResponse;
import com.example.userapi.entity.Service;
import com.example.userapi.exception.ServiceNotFoundException;
import com.example.userapi.repository.ServiceRepository;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ServiceCatalogService {
    private final ServiceRepository services;

    public ServiceCatalogService(ServiceRepository services) {
        this.services = services;
    }

    public List<ServiceResponse> list() {
        return services.findAll(Sort.by("id")).stream().map(ServiceResponse::from).toList();
    }

    public ServiceResponse get(Long id) {
        return ServiceResponse.from(requireService(id));
    }

    Service requireService(Long id) {
        return services.findById(id).orElseThrow(() -> new ServiceNotFoundException("Service not found: " + id));
    }
}
