package com.ubt.featureflags.presentation.flags;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ubt.featureflags.business.flags.FlagService;
import com.ubt.featureflags.common.auth.CurrentUser;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/flags")
public class FlagController {

    private final FlagService flagService;
    private final CurrentUser currentUser;

    public FlagController(FlagService flagService, CurrentUser currentUser) {
        this.flagService = flagService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlagResponse createFlag(@Valid @RequestBody CreateFlagRequest req) {
        return FlagResponse.from(flagService.createFlag(
                req.key(), req.name(), req.description(), currentUser.getActor()));
    }

    @PostMapping("/{key}/variations")
    public FlagResponse addVariation(@PathVariable String key, @Valid @RequestBody VariationRequest req) {
        return FlagResponse.from(flagService.addVariation(key, req.key(), req.value(), currentUser.getActor()));
    }

    @PostMapping("/{key}/activate")
    public FlagResponse activateFlag(@PathVariable String key) {
        return FlagResponse.from(flagService.activateFlag(key, currentUser.getActor()));
    }

    @PostMapping("/{key}/disable")
    public FlagResponse disableFlag(@PathVariable String key) {
        return FlagResponse.from(flagService.disableFlag(key, currentUser.getActor()));
    }

    @PostMapping("/{key}/archive")
    public FlagResponse archiveFlag(@PathVariable String key) {
        return FlagResponse.from(flagService.archiveFlag(key, currentUser.getActor()));
    }

    @PutMapping("/{key}/configurations/{env}")
    public ConfigurationResponse updateConfiguration(@PathVariable String key, @PathVariable String env,
                                                     @Valid @RequestBody ConfigurationRequest req) {
        return ConfigurationResponse.from(flagService.updateConfiguration(
                key, env, req.enabled(), req.defaultVariationKey(), currentUser.getActor()));
    }

    @GetMapping("/{key}/configurations/{env}")
    public ConfigurationResponse getConfiguration(@PathVariable String key, @PathVariable String env) {
        return ConfigurationResponse.from(flagService.getConfiguration(key, env));
    }

    @GetMapping
    public List<FlagResponse> getFlags() {
        return flagService.getFlags().stream().map(FlagResponse::from).toList();
    }

    @GetMapping("/{key}")
    public FlagResponse getFlag(@PathVariable String key) {
        return FlagResponse.from(flagService.getFlag(key));
    }
}