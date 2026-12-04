package com.sysprotect.receitasmedicas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IaJsonConfiguration {

    @Bean
    public ObjectMapper iaObjectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
