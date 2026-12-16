package com.ubt.featureflags.business.flags;

import java.time.LocalDateTime;

    public final class FlagChangeEvent {

        private final String flagKey;
        private final String environmentKey;
        private final ChangeAction action;
        private final String actor;
        private final String oldValue;
        private final String newValue;
        private final LocalDateTime timestamp;

        public FlagChangeEvent(String flagKey, String environmentKey, ChangeAction action, String actor, String oldValue, String newValue) {
            
            if (flagKey == null || flagKey.isBlank()) {
                throw new IllegalArgumentException("Flag Key nuk mund te jete bosh");
            }
            if (action == null) {
                throw new IllegalArgumentException("Action nuk mund te jete bosh");
            }
            
            this.flagKey = flagKey;
            this.environmentKey = environmentKey;
            this.action = action;
            this.actor = actor;
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.timestamp = LocalDateTime.now();
        }

        public String getFlagKey() {
            return flagKey;
        }

        public String getEnvironmentKey() {
            return environmentKey;
        }

        public ChangeAction getAction() {
            return action;
        }

        public String getActor() {
            return actor;
        }

        public String getOldValue() {
            return oldValue;
        }

        public String getNewValue() {
            return newValue;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }
    }