package com.animesh.JobPortal.config;


import com.animesh.JobPortal.enums.TokenType;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {

    //    // These two will be bound from YAML: jwt.access.* and jwt.refresh.*
    private TokenConfig refresh;

    private TokenConfig access;


    @Data
    public static class TokenConfig{
        // Base64-encoded secret value (must be sufficiently long)
        private String secret;
        // expiration time in minutes
        private Long expiration;
    }
}
