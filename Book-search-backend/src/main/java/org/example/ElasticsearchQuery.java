package org.example;

import java.util.ArrayList;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class ElasticsearchQuery {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final ElasticsearchClient client;
    protected final String indexName;

    protected ElasticsearchQuery(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    protected List<Person> extractPersons(SearchResponse<Person> response) {
        List<Person> persons = new ArrayList<>();

        for (Hit<Person> hit : response.hits().hits()) {
            Person person = hit.source();
            if (person == null) {
                continue;
            }

            person.setId(hit.id());
            persons.add(person);
        }

        return persons;
    }

    protected void logSearchResults(String label, SearchResponse<Person> response) {
        List<Hit<Person>> hits = response.hits().hits();

        logger.info("{} returned {} hit(s)", label, hits.size());

        for (Hit<Person> hit : hits) {
            Person person = hit.source();
            if (person == null) {
                logger.info("Hit id={} has no source", hit.id());
                continue;
            }

            logger.info(
                    "Hit id={}, fullName={}, age={}, dateOfBirth={}",
                    hit.id(),
                    person.getFullName(),
                    person.getAge(),
                    person.getDateOfBirth()
            );
        }
    }
}
