package co.sena.adso.simulador.config;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public ClientHttpRequestFactoryBuilder<SimpleClientHttpRequestFactory> clientHttpRequestFactoryBuilder() {
        return ClientHttpRequestFactoryBuilder.simple();
    }

    @Bean
    public ClientHttpRequestFactorySettings clientHttpRequestFactorySettings() {
        return ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(2))
                .withReadTimeout(Duration.ofSeconds(2));
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public RestClientCustomizer restClientTimeoutCustomizer() {
        return builder -> {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(Duration.ofSeconds(2));
            requestFactory.setReadTimeout(Duration.ofSeconds(2));
            builder.requestFactory(requestFactory);
        };
    }
}
