package org.example;

import java.io.IOException;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;

/**
 * Term query: Searches for the exact term
 */
public class ElasticsearchTermQuery extends ElasticsearchQuery {
    public ElasticsearchTermQuery(ElasticsearchClient client, String indexName) {
        super(client, indexName);
    }

    public List<Person> searchByFullName(String fullName) throws IOException {
        SearchResponse<Person> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .term(t -> t
                                        .field("fullName.keyword")
                                        .value(fullName)
                                )
                        ),
                Person.class);

        logSearchResults("Term query for fullName=" + fullName, response);
        return extractPersons(response);
    }
}
