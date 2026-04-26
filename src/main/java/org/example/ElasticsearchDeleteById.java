package org.example;

import java.io.IOException;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.DeleteResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElasticsearchDeleteById {
    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchDeleteById.class);
    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchDeleteById(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    public DeleteDocumentResponse deletePersonById(String documentId) throws IOException {
        DeleteResponse response = client.delete(d -> d
                .index(indexName)
                .id(documentId));

        logger.info("Deleted document id: {}", response.id());
        logger.info("Delete result: {}", response.result());
        logger.info("Index: {}", response.index());
        return new DeleteDocumentResponse(response.id(), response.index(), response.result().jsonValue());
    }
}
