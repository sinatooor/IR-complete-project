package org.example;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.GetResponse;

public class ElasticsearchBookById {
    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchBookById(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    public Map<String, Object> getById(String documentId) throws IOException {
        GetResponse<Map> response = client.get(g -> g
                        .index(indexName)
                        .id(documentId),
                Map.class);

        if (!response.found() || response.source() == null) {
            return null;
        }

        Map<String, Object> document = new LinkedHashMap<>(response.source());
        document.put("id", response.id());
        return document;
    }
}
