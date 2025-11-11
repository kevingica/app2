package com.example.partner.bootstrap;

import com.example.partner.dto.CreateServiceRequest;
import com.example.partner.service.KnowledgeClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartupRegistrar implements CommandLineRunner {

    private final KnowledgeClient kc;

    @Value("${partner.create-initial-service:false}")
    private boolean createInitialService;

    @Override
    public void run(String... args) throws Exception {
        if (createInitialService) {
            System.out.println("Creating initial service in knowledge-service...");
            CreateServiceRequest req = new CreateServiceRequest();
            req.setName("partner-integration-service");
            req.setOwner("partner-team");
            req.setDescription("Created by partner-service on startup for integration testing");
            var resp = kc.createService(req);
            System.out.println("Created service: " + resp);
        } else {
            System.out.println("StartupRegistrar: createInitialService=false, skipping initial create.");
        }
    }
}
