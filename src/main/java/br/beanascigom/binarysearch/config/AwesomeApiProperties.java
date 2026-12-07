package br.beanascigom.binarysearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "awesome-api")
public record AwesomeApiProperties(
        String baseUrl,
        Duration connectTimeout,
        Duration readTimeout
) {
}
