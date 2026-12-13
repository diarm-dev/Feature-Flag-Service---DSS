package com.ubt.featureflags.presentation.flags;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ubt.featureflags.business.flags.EnvironmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/environments")
public class EnvironmentController {

    private final EnvironmentService environmentService;

    public EnvironmentController(EnvironmentService environmentService) {
        this.environmentService = environmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnvironmentResponse createEnvironment(@Valid @RequestBody EnvironmentRequest req) {
        return EnvironmentResponse.from(
                environmentService.createEnvironment(req.key(), req.name(), req.production()));
    }

    @GetMapping
    public List<EnvironmentResponse> getEnvironments() {
        return environmentService.getEnvironments().stream().map(EnvironmentResponse::from).toList();
    }
}