package org.example;

import java.io.IOException;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.GetResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElasticsearchDocumentById {
    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchDocumentById.class);
    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchDocumentById(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    public Person getPersonById(String documentId) throws IOException {
        GetResponse<Person> response = client.get(g -> g
                        .index(indexName)
                        .id(documentId),
                Person.class);

        if (!response.found() || response.source() == null) {
            logger.info("No document found for id={}", documentId);
            return null;
        }

        Person person = response.source();
        person.setId(response.id());
        logger.info(
                "Retrieved document id={}, fullName={}, age={}, dateOfBirth={}",
                response.id(),
                person.getFullName(),
                person.getAge(),
                person.getDateOfBirth()
        );
        return person;
    }
}
