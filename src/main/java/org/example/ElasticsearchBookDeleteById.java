package org.example;

import java.io.IOException;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.DeleteResponse;

public class ElasticsearchBookDeleteById {
    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchBookDeleteById(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    public DeleteDocumentResponse deleteById(String documentId) throws IOException {
        DeleteResponse response = client.delete(d -> d
                .index(indexName)
                .id(documentId));

        return new DeleteDocumentResponse(response.id(), response.index(), response.result().jsonValue());
    }
}
