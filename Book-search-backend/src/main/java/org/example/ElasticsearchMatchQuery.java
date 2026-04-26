package org.example;

import java.io.IOException;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;

/**
 * Match query: allows variations in wordins or case (upper-case/lower-case)
 */
public class ElasticsearchMatchQuery extends ElasticsearchQuery {
    public ElasticsearchMatchQuery(ElasticsearchClient client, String indexName) {
        super(client, indexName);
    }

    public List<Person> searchByFullName(String searchText) throws IOException {
        SearchResponse<Person> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .match(m -> m
                                        .field("fullName")
                                        .query(searchText)
                                )
                        ),
                Person.class);

        logSearchResults("Match query for fullName=" + searchText, response);
        return extractPersons(response);
    }
}
