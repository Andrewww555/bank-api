package com.example.demo.services;

import com.example.demo.model.entities.Manager;
import com.example.demo.model.enums.ManagerStatus;
import com.example.demo.repository.ManagerRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ManagerService {
    //private final Map<UUID, Manager> managerRepository = new HashMap<>();
    private ManagerRepository managerRepository;

    public ManagerService(ManagerRepository managerRepository) {
        this.managerRepository = managerRepository;
    }

    public Manager createManager(String name, String lastname, String email, String password) {
        Manager manager = new Manager();
        manager.setId(UUID.randomUUID());
        manager.setName(name);
        manager.setLastname(lastname);
        manager.setEmail(email);
        manager.setPassword(password);
        manager.setCreatedAt(OffsetDateTime.now());
        manager.setUpdatedAt(OffsetDateTime.now());
        manager.setStatus(ManagerStatus.ACTIVE);
        managerRepository.save(manager);
        return manager;
    }

    public Manager updateManager(Manager manager) {
        manager.setUpdatedAt(OffsetDateTime.now());
        managerRepository.save(manager);
        return manager;
    }

    public Manager getManager(UUID managerId) {
        return managerRepository.findById(managerId).orElse(null);
    }

    public List<Manager> getAll() {
        return managerRepository.findAll();
    }
}
