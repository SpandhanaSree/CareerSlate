
package com.applysync.backend.controller;

import com.applysync.backend.model.Application;
import com.applysync.backend.repository.UserRepository;
import com.applysync.backend.service.ApplicationService;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    public ApplicationController(
            ApplicationService applicationService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    private String getCurrentUserId() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal()
                .toString();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"))
                .getId();
    }

    @PostMapping
    public Application createApplication(
            @RequestBody Application application) {

        String userId = getCurrentUserId();

        application.setUserId(userId);

        return applicationService.createApplication(application);
    }

    @GetMapping
    public List<Application> getMyApplications() {

        String userId = getCurrentUserId();

        System.out.println("DEBUG - Logged-in MongoDB userId: " + userId);

        List<Application> applications =
                applicationService.getApplicationsByUser(userId);

        System.out.println("DEBUG - Applications found: " + applications.size());

        return applications;
    }

    @GetMapping("/{id}")
    public Application getApplicationById(
            @PathVariable String id) {

        String userId = getCurrentUserId();

        return applicationService.getApplicationById(id, userId);
    }

    @PutMapping("/{id}")
    public Application updateApplication(
            @PathVariable String id,
            @RequestBody Application application) {

        String userId = getCurrentUserId();

        return applicationService.updateApplication(
                id, userId, application);
    }

    @DeleteMapping("/{id}")
    public String deleteApplication(@PathVariable String id) {

        String userId = getCurrentUserId();

        applicationService.deleteApplication(id, userId);

        return "Application deleted successfully";
    }
}
