package com.example.voiture.client;

import com.example.voiture.model.Client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-client")
public interface ClientServiceClient {

    @GetMapping("/clients/{id}")
    Client getClientById(@PathVariable("id") Long id);
}
