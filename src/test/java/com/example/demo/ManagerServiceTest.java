package com.example.demo;

import com.example.demo.model.entities.Manager;
import com.example.demo.services.ManagerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class ManagerServiceTest {
    @Autowired
    protected ManagerService managerService;


    @BeforeEach
    void setUp() {

    }

    @Test
    void testCreateManager() {
        Manager manager = managerService.createManager("Alice", "Smith", "alice.smith@example.com",
                "password!123");
        Assertions.assertNotNull(managerService.getManager(manager.getId()), "Должен быть создан объект");
        Assertions.assertEquals("Alice", managerService.getManager(manager.getId()).getName());
        Assertions.assertEquals("Smith", managerService.getManager(manager.getId()).getLastname());
    }

    @Test
    void testUpdateManager() throws InterruptedException {
        Manager manager = managerService.createManager("Alice", "Smith", "alice.smith@example.com",
                "password!123");
        manager.setEmail("new.smith@example.com");
        Thread.sleep(2000);
        Manager updateManager = managerService.updateManager(manager);
        Assertions.assertEquals("new.smith@example.com", updateManager.getEmail());
        Assertions.assertTrue(updateManager.getUpdatedAt().isAfter(updateManager.getCreatedAt()));
    }
}
