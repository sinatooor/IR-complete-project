package org.example;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticsearchConfig {
    private final ElasticsearchClientFactory clientFactory = new ElasticsearchClientFactory();

    @Bean(destroyMethod = "close")
    public Rest5Client rest5Client(@Value("${elasticsearch.url}") String elasticsearchUrl) {
        return clientFactory.createRestClient(elasticsearchUrl);
    }

    @Bean(destroyMethod = "close")
    public Rest5ClientTransport elasticsearchTransport(Rest5Client rest5Client) {
        return new Rest5ClientTransport(rest5Client, new co.elastic.clients.json.jackson.JacksonJsonpMapper());
    }

    @Bean
    public ElasticsearchClient elasticsearchClient(Rest5ClientTransport transport) {
        return new ElasticsearchClient(transport);
    }
}
