package org.example;

import java.io.IOException;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.SimpleQueryStringQuery;
import co.elastic.clients.elasticsearch.core.SearchResponse;

public class ElasticsearchComplexQuery extends ElasticsearchQuery {
    public ElasticsearchComplexQuery(ElasticsearchClient client, String indexName) {
        super(client, indexName);
    }

    public List<Person> searchByAgeRangeWithBoolQuery(double minAge, double maxAge) throws IOException {
        Query ageQuery = RangeQuery.of(r -> r
                .number(n -> n
                        .field("age")
                        .gte(minAge)
                        .lte(maxAge)))
                ._toQuery();

        SearchResponse<Person> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .bool(b -> b
                                        .must(ageQuery))),
                Person.class);

        logSearchResults("Complex range query for age between " + minAge + " and " + maxAge, response);
        return extractPersons(response);
    }

    public List<Person> searchByFullNameWithMatchQuery(String searchText) throws IOException {
        Query fullNameQuery = MatchQuery.of(m -> m
                .field("fullName")
                .query(searchText))
                ._toQuery();

        SearchResponse<Person> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .bool(b -> b
                                        .must(fullNameQuery))),
                Person.class);

        logSearchResults("Complex match query for fullName=" + searchText, response);
        return extractPersons(response);
    }

    public List<Person> searchByWildcardName(String wildcardQuery) throws IOException {
        Query doeContainsQuery = SimpleQueryStringQuery.of(q -> q
                .query(wildcardQuery))
                ._toQuery();

        SearchResponse<Person> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .bool(b -> b
                                        .must(doeContainsQuery))),
                Person.class);

        logSearchResults("Complex wildcard query=" + wildcardQuery, response);
        return extractPersons(response);
    }
}
