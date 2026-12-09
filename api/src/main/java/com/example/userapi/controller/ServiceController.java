package com.example.userapi.controller;

import com.example.userapi.dto.ServiceResponse;
import com.example.userapi.service.ServiceCatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {
    private final ServiceCatalogService catalog;

    public ServiceController(ServiceCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<ServiceResponse> list() {
        return catalog.list();
    }

    @GetMapping("/{id}")
    public ServiceResponse get(@PathVariable Long id) {
        return catalog.get(id);
    }
}
