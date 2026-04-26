package org.example;

import java.net.URI;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;

public class ElasticsearchClientFactory {
    public Rest5Client createRestClient(String elasticsearchUrl) {
        return Rest5Client.builder(URI.create(elasticsearchUrl)).build();
    }

    public ElasticsearchClient createClient(Rest5Client restClient) {
        ElasticsearchTransport transport =
                new Rest5ClientTransport(restClient, new JacksonJsonpMapper());

        return new ElasticsearchClient(transport);
    }
}
