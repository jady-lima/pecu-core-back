package com.pecucore.system.core.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(AgroCoreProperties.class)
public class AgroCoreConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
