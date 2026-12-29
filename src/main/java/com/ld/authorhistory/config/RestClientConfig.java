package com.ld.authorhistory.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient hackerrankRestClient(RestClient.Builder builder,
                                           @Value("${hackerrank.api.base-url:https://jsonmock.hackerrank.com}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}

