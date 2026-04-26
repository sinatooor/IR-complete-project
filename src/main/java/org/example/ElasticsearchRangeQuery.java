package org.example;

import java.io.IOException;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;

public class ElasticsearchRangeQuery extends ElasticsearchQuery {
    public ElasticsearchRangeQuery(ElasticsearchClient client, String indexName) {
        super(client, indexName);
    }

    public List<Person> searchByAgeRange(double minAge, double maxAge) throws IOException {
        SearchResponse<Person> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .range(r -> r
                                        .number(n -> n
                                                .field("age")
                                                .gte(minAge)
                                                .lte(maxAge)
                                        )
                                )
                        ),
                Person.class);

        logSearchResults("Range query for age between " + minAge + " and " + maxAge, response);
        return extractPersons(response);
    }
}
