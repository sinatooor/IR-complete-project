package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);
    private static Properties properties;

    public static void main(String[] args) {
        try {
            run();
        } catch (IOException e) {
            logger.error("Application failed", e);
        }
    }

    private static void run() throws IOException {
        properties = loadProperties();
        logger.info("");
        logger.info("Application started!");
        logger.info("Loaded application properties");
        ElasticsearchClientFactory clientFactory = new ElasticsearchClientFactory();
        String elasticsearchUrl = properties.getProperty("elasticsearch.url");
        String indexName = properties.getProperty("elasticsearch.index");
        String jsonResource = properties.getProperty("elasticsearch.json.resource.testperson");
        String booksIndexName = properties.getProperty("elasticsearch.index.books");
        String booksJsonResource = properties.getProperty("elasticsearch.json.resource.testbooks");

        try (Rest5Client restClient = clientFactory.createRestClient(elasticsearchUrl)) {
            ElasticsearchClient client = clientFactory.createClient(restClient);
            ElasticsearchIndexer indexer = new ElasticsearchIndexer(
                    client,
                    indexName,
                    jsonResource,
                    booksIndexName,
                    booksJsonResource);
            ElasticsearchMatchQuery matchQuery = new ElasticsearchMatchQuery(client, indexName);
            ElasticsearchTermQuery termQuery = new ElasticsearchTermQuery(client, indexName);
            ElasticsearchRangeQuery rangeQuery = new ElasticsearchRangeQuery(client, indexName);
            ElasticsearchComplexQuery complexQuery = new ElasticsearchComplexQuery(client, indexName);
            ElasticsearchDocumentById documentById = new ElasticsearchDocumentById(client, indexName);
            ElasticsearchDeleteById deleteById = new ElasticsearchDeleteById(client, indexName);

            indexer.indexTestBooksFromJson();

            runIndexingExamples(indexer);
            runQueryExamples(matchQuery, termQuery, rangeQuery);
            runComplexQueryExamples(complexQuery);
            runDocumentByIdExamples(indexer, documentById, deleteById);
        }
    }

    private static Properties loadProperties() throws IOException {
        Properties properties = new Properties();

        try (InputStream inputStream = App.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (inputStream == null) {
                throw new IOException("Could not find application.properties");
            }
            properties.load(inputStream);
        }

        return properties;
    }

    private static void runIndexingExamples(ElasticsearchIndexer indexer) throws IOException {
        indexer.indexSamplePerson();
        indexer.indexPersonFromJson();
    }

    private static void runQueryExamples(
            ElasticsearchMatchQuery matchQuery,
            ElasticsearchTermQuery termQuery,
            ElasticsearchRangeQuery rangeQuery) throws IOException {
        matchQuery.searchByFullName("John");
        termQuery.searchByFullName("Mark Doe");
        rangeQuery.searchByAgeRange(0, 40);
    }

    private static void runComplexQueryExamples(ElasticsearchComplexQuery complexQuery) throws IOException {
        complexQuery.searchByAgeRangeWithBoolQuery(5, 15);
        complexQuery.searchByFullNameWithMatchQuery("John");
        complexQuery.searchByWildcardName("*Doe");
    }

    private static void runDocumentByIdExamples(
            ElasticsearchIndexer indexer,
            ElasticsearchDocumentById documentById,
            ElasticsearchDeleteById deleteById) throws IOException {
        documentById.getPersonById(indexer.getJsonPersonDocumentId());
        deleteById.deletePersonById(indexer.getSamplePersonDocumentId());
    }

    public static Properties getProperties() {
        return properties;
    }
}
