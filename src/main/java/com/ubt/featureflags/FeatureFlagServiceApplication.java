package com.ubt.featureflags;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Pika e nisjes se Feature Flag Service.
 * Paketat ndjekin arkitekturen me shtresa te SAD-it: presentation, business, data dhe common.
 */
@SpringBootApplication
public class FeatureFlagServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeatureFlagServiceApplication.class, args);
    }
}
