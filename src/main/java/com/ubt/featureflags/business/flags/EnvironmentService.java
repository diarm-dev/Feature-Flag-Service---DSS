package com.ubt.featureflags.business.flags;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ubt.featureflags.data.flags.EnvironmentEntity;
import com.ubt.featureflags.data.flags.EnvironmentRepository;

@Service
public class EnvironmentService {

    private final EnvironmentRepository environmentRepository;

    public EnvironmentService(EnvironmentRepository environmentRepository) {
        this.environmentRepository = environmentRepository;
    }

    @Transactional
    public Environment createEnvironment(String key, String name, boolean isProduction) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key i ambientit nuk mund te jete bosh");
        }
        if (environmentRepository.existsByKey(key)) {
            throw new IllegalArgumentException("Ambienti '" + key + "' ekziston tashme");
        }
        EnvironmentEntity saved = environmentRepository.save(new EnvironmentEntity(key, name, isProduction));
        return toEnvironment(saved);
    }

    @Transactional(readOnly = true)
    public List<Environment> getEnvironments() {
        return environmentRepository.findAll().stream().map(EnvironmentService::toEnvironment).toList();
    }

    private static Environment toEnvironment(EnvironmentEntity e) {
        return new Environment(e.getKey(), e.getName(), e.isProduction());
    }
}