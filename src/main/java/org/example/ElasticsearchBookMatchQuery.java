package org.example;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;

public class ElasticsearchBookMatchQuery extends ElasticsearchBookQuerySupport {
    public ElasticsearchBookMatchQuery(ElasticsearchClient client, String indexName) {
        super(client, indexName);
    }

    public List<Map<String, Object>> searchMatchByBookName(String value) throws IOException {
        return searchSingleField("book_name", value);
    }

    public List<Map<String, Object>> searchMatchByAuthorName(String value) throws IOException {
        return searchSingleField("author_name", value);
    }

    public List<Map<String, Object>> searchAnyTextFields(BookSearchRequest request) throws IOException {
        List<Query> clauses = new ArrayList<>();
        for (String fieldName : extractTextFields(request)) {
            clauses.add(matchFieldQuery(fieldName, getTextValue(request, fieldName)));
        }

        return searchClauses(clauses);
    }

    private List<Map<String, Object>> searchSingleField(String fieldName, String value) throws IOException {
        return searchClauses(List.of(matchFieldQuery(fieldName, value)));
    }

    private List<Map<String, Object>> searchClauses(List<Query> clauses) throws IOException {
        if (clauses.isEmpty()) {
            return List.of();
        }

        SearchResponse<Map> response = client.search(s -> s
                        .index(indexName)
                        .query(q -> q
                                .bool(b -> b.must(clauses))),
                Map.class);

        return extractDocuments(response);
    }
}
