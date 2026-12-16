package com.ubt.featureflags.business.flags;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ubt.featureflags.data.flags.EnvironmentRepository;
import com.ubt.featureflags.data.flags.FeatureFlagEntity;
import com.ubt.featureflags.data.flags.FeatureFlagRepository;
import com.ubt.featureflags.data.flags.FlagConfigurationEntity;
import com.ubt.featureflags.data.flags.FlagConfigurationRepository;
import com.ubt.featureflags.data.flags.VariationEntity;

@Service
public class FlagService {

    private final FeatureFlagRepository flagRepository;
    private final FlagConfigurationRepository configurationRepository;
    private final EnvironmentRepository environmentRepository;
    private final List<FlagChangeListener> listeners = new CopyOnWriteArrayList<>();

    public FlagService(FeatureFlagRepository flagRepository, FlagConfigurationRepository configurationRepository, EnvironmentRepository environmentRepository) {
        this.flagRepository = flagRepository;
        this.configurationRepository = configurationRepository;
        this.environmentRepository = environmentRepository;
    }

    @Transactional
    public FeatureFlag createFlag(String key, String name, String description, String actor) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key i flag-ut nuk mund te jete bosh");
        } 
        if (flagRepository.existsByKey(key)) {
            throw new IllegalArgumentException("Flag-u '" + key + "'ekziston tashme");
        }
        FeatureFlag flag = new FeatureFlag(key, name, description, actor);
        flagRepository.save(new FeatureFlagEntity(flag.getKey(), flag.getName(), flag.getDescription(),
                flag.getState().getName(), flag.getCreatedAt(), flag.getCreatedBy()));
        notifyListeners(new FlagChangeEvent(key, null, ChangeAction.CREATED, actor,
                null, flag.getState().getName()));
        return flag;
    }

    @Transactional
    public FeatureFlag addVariation(String flagKey, String variationKey, String value, String actor) {
        FeatureFlagEntity entity = findFlagEntity(flagKey);
        FeatureFlag flag = toFlag(entity);
        flag.addVariation(new Variation(variationKey, value));
        entity.getVariations().add(new VariationEntity(variationKey, value));
        flagRepository.save(entity);
        notifyListeners(new FlagChangeEvent(flagKey, null, ChangeAction.UPDATED, actor,
                null, "variacioni " + variationKey + "=" + value));
        return flag;
    }

    @Transactional
    public FeatureFlag activateFlag(String flagKey, String actor) {
        return applyTransition(flagKey, actor, ChangeAction.ACTIVATED, FeatureFlag::activate);
    }

    @Transactional
    public FeatureFlag disableFlag(String flagKey, String actor) {
        return applyTransition(flagKey, actor, ChangeAction.DISABLED, FeatureFlag::disable);
    }

    @Transactional
    public FeatureFlag archiveFlag(String flagKey, String actor) {
        return applyTransition(flagKey, actor, ChangeAction.ARCHIVED, FeatureFlag::archive);
    }

    @Transactional(readOnly = true)
    public FeatureFlag getFlag(String flagKey) {
        return toFlag(findFlagEntity(flagKey));
    }

    @Transactional(readOnly = true)
    public List<FeatureFlag> getFlags() {
        return flagRepository.findAll().stream().map(this::toFlag).toList();
    }

    @Transactional
    public FlagConfiguration updateConfiguration(String flagKey, String envKey, boolean enabled,
                                                 String defaultVariationKey, String actor) {
        FeatureFlag flag = toFlag(findFlagEntity(flagKey));
        requireNotArchived(flag, "updateConfiguration");
        if (!environmentRepository.existsByKey(envKey)) {
            throw new NoSuchElementException("Ambienti '" + envKey + "' nuk ekziston");
        }
        if (defaultVariationKey != null && flag.getVariation(defaultVariationKey) == null) {
            throw new IllegalArgumentException("Variacioni '" + defaultVariationKey
                    + "' nuk ekziston te flag-u " + flagKey);
        }

        FlagConfigurationEntity entity = configurationRepository
                .findByFlagKeyAndEnvironmentKey(flagKey, envKey)
                .orElseGet(() -> new FlagConfigurationEntity(flagKey, envKey, false, null, 0, LocalDateTime.now()));
        FlagConfiguration config = toConfiguration(entity);
        String oldValue = entity.getId() == null ? null : config.toSnapshot().toString();

        config.update(enabled, defaultVariationKey);
        config.incrementVersion();
        copyToEntity(config, entity);
        configurationRepository.save(entity);

        notifyListeners(new FlagChangeEvent(flagKey, envKey, ChangeAction.UPDATED, actor,
                oldValue, config.toSnapshot().toString()));
        return config;
    }

    @Transactional(readOnly = true)
    public FlagConfiguration getConfiguration(String flagKey, String envKey) {
        findFlagEntity(flagKey);
        return toConfiguration(findConfigEntity(flagKey, envKey));
    }

    @Transactional
    public FlagConfiguration recordRuleChange(String flagKey, String envKey, String oldValue,
                                              String newValue, String actor) {
        requireNotArchived(toFlag(findFlagEntity(flagKey)), "recordRuleChange");
        FlagConfigurationEntity entity = findConfigEntity(flagKey, envKey);
        FlagConfiguration config = toConfiguration(entity);

        config.incrementVersion();
        copyToEntity(config, entity);
        configurationRepository.save(entity);

        notifyListeners(new FlagChangeEvent(flagKey, envKey, ChangeAction.UPDATED, actor, oldValue, newValue));
        return config;
    }

    @Transactional
    public FlagConfiguration restoreConfiguration(String flagKey, String envKey,
                                                  ConfigurationSnapshot snapshot, String actor) {
        if (snapshot == null) {
            throw new IllegalArgumentException("Snapshot-i nuk mund te jete null");
        }
        requireNotArchived(toFlag(findFlagEntity(flagKey)), "restoreConfiguration");
        FlagConfigurationEntity entity = findConfigEntity(flagKey, envKey);
        FlagConfiguration config = toConfiguration(entity);
        if (snapshot.getVersion() >= config.getVersion()) {
            throw new IllegalArgumentException("Versioni " + snapshot.getVersion()
                    + " nuk eshte version i meparshem");
        }

        String oldValue = config.toSnapshot().toString();
        config.restore(snapshot);
        config.incrementVersion();
        copyToEntity(config, entity);
        configurationRepository.save(entity);

        notifyListeners(new FlagChangeEvent(flagKey, envKey, ChangeAction.ROLLED_BACK, actor,
                oldValue, config.toSnapshot().toString()));
        return config;
    }

    public void addListener(FlagChangeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener-i nuk mund te jete null");
        }
        listeners.add(listener);
    }

    private void notifyListeners(FlagChangeEvent event) {
        for (FlagChangeListener listener : listeners) {
            listener.onFlagChanged(event);
        }
    }

    private FeatureFlag applyTransition(String flagKey, String actor, ChangeAction action,
                                        Consumer<FeatureFlag> transition) {
        FeatureFlagEntity entity = findFlagEntity(flagKey);
        FeatureFlag flag = toFlag(entity);
        String oldState = flag.getState().getName();

        transition.accept(flag);

        String newState = flag.getState().getName();
        entity.setState(newState);
        flagRepository.save(entity);
        notifyListeners(new FlagChangeEvent(flagKey, null, action, actor, oldState, newState));
        return flag;
    }

    private FeatureFlagEntity findFlagEntity(String flagKey) {
        return flagRepository.findByKey(flagKey)
                .orElseThrow(() -> new NoSuchElementException("Flag-u '" + flagKey + "' nuk ekziston"));
    }

    private FlagConfigurationEntity findConfigEntity(String flagKey, String envKey) {
        return configurationRepository.findByFlagKeyAndEnvironmentKey(flagKey, envKey)
                .orElseThrow(() -> new NoSuchElementException(
                        "Konfigurimi per '" + flagKey + "' ne '" + envKey + "' nuk ekziston"));
    }

    private static void requireNotArchived(FeatureFlag flag, String operation) {
        if (flag.getState() instanceof ArchivedState) {
            throw new IllegalStateTransitionException(flag.getState().getName(), operation);
        }
    }

    private FeatureFlag toFlag(FeatureFlagEntity e) {
        List<Variation> variations = e.getVariations().stream()
                .map(v -> new Variation(v.getKey(), v.getValue()))
                .toList();
        return new FeatureFlag(e.getKey(), e.getName(), e.getDescription(), stateFromName(e.getState()),
                e.getCreatedAt(), e.getCreatedBy(), variations);
    }

    private static FlagConfiguration toConfiguration(FlagConfigurationEntity e) {
        return new FlagConfiguration(e.getFlagKey(), e.getEnvironmentKey(), e.isEnabled(),
                e.getDefaultVariationKey(), e.getVersion(), e.getUpdatedAt());
    }

    private static void copyToEntity(FlagConfiguration c, FlagConfigurationEntity e) {
        e.setEnabled(c.isEnabled());
        e.setDefaultVariationKey(c.getDefaultVariationKey());
        e.setVersion(c.getVersion());
        e.setUpdatedAt(c.getUpdatedAt());
    }

    private static FlagState stateFromName(String name) {
        return switch (name) {
            case "ACTIVE" -> new ActiveState();
            case "DISABLED" -> new DisabledState();
            case "ARCHIVED" -> new ArchivedState();
            default -> new DraftState();
        };
    }
}