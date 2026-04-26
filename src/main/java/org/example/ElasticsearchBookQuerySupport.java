package org.example;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;

public abstract class ElasticsearchBookQuerySupport {
    protected final ElasticsearchClient client;
    protected final String indexName;

    protected ElasticsearchBookQuerySupport(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    protected List<Map<String, Object>> extractDocuments(SearchResponse<Map> response) {
        List<Map<String, Object>> documents = new ArrayList<>();

        for (Hit<Map> hit : response.hits().hits()) {
            if (hit.source() == null) {
                continue;
            }

            Map<String, Object> document = new LinkedHashMap<>(hit.source());
            document.put("id", hit.id());
            documents.add(document);
        }

        return documents;
    }

    protected List<String> extractTextFields(BookSearchRequest request) {
        List<String> fields = new ArrayList<>();

        for (Field field : BookSearchRequest.class.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(request);
                if (value instanceof String stringValue && !stringValue.isBlank()) {
                    fields.add(field.getName());
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Failed to inspect book search request", e);
            }
        }

        return fields;
    }

    protected String getTextValue(BookSearchRequest request, String fieldName) {
        try {
            Field field = BookSearchRequest.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(request);
            if (value instanceof String stringValue && !stringValue.isBlank()) {
                return stringValue;
            }
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to read book search request field: " + fieldName, e);
        }
    }

    protected Query matchFieldQuery(String fieldName, String value) {
        return Query.of(q -> q
                .match(m -> m
                        .field(fieldName)
                        .query(value)));
    }

    protected Query termFieldQuery(String fieldName, String value) {
        return Query.of(q -> q
                .term(t -> t
                        .field(fieldName + ".keyword")
                        .value(value)));
    }

    protected Query wildcardFieldQuery(String fieldName, String value) {
        return Query.of(q -> q
                .wildcard(w -> w
                        .field(fieldName + ".keyword")
                        .value(value)));
    }
}
