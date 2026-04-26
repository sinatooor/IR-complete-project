package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElasticsearchIndexer {
    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchIndexer.class);
    private static final String DEFAULT_BOOK_DESCRIPTION = "no description in json";
    private final ElasticsearchClient client;
    private final String indexName;
    private final String booksIndexName;
    private final String testPersonJsonResourcePath;
    private final String testBooksJsonResourcePath;
    private final ObjectMapper objectMapper;
    private String samplePersonDocumentId;
    private String jsonPersonDocumentId;

    public ElasticsearchIndexer(
            ElasticsearchClient client,
            String indexName,
            String testPersonJsonResourcePath,
            String booksIndexName,
            String testBooksJsonResourcePath) {
        this.client = client;
        this.indexName = indexName;
        this.booksIndexName = booksIndexName;
        this.testPersonJsonResourcePath = "/" + testPersonJsonResourcePath;
        this.testBooksJsonResourcePath = "/" + testBooksJsonResourcePath;
        this.objectMapper = new ObjectMapper();
    }

    public void indexSamplePerson() throws IOException {
        String documentId = UUID.randomUUID().toString();
        Person person = new Person(documentId, 20, "Mark Doe", 1471466076564L);
        IndexResponse response = indexPersonDocument(person);

        samplePersonDocumentId = response.id();
        logger.info("Object example");
        printIndexResponse(response);
    }

    public void indexTestBooksFromJson() throws IOException {
        try (InputStream inputStream = App.class.getResourceAsStream(testBooksJsonResourcePath)) {
            if (inputStream == null) {
                throw new IOException("Could not find resource: " + testBooksJsonResourcePath);
            }

            List<LinkedHashMap<String, Object>> rawBooks = objectMapper.readValue(
                    inputStream,
                    new TypeReference<List<LinkedHashMap<String, Object>>>() {
                    });

            for (Map<String, Object> rawBook : rawBooks) {
                Book book = toBook(rawBook);
                IndexResponse response = indexBookDocument(book);
                logger.info("Book JSON example");
                printIndexResponse(response);
            }
        }
    }

    public void indexPersonFromJson() throws IOException {
        String documentId = UUID.randomUUID().toString();

        try (InputStream inputStream = App.class.getResourceAsStream(testPersonJsonResourcePath)) {
            if (inputStream == null) {
                throw new IOException("Could not find resource: " + testPersonJsonResourcePath);
            }

            IndexResponse response = client.index(i -> i
                    .index(indexName)
                    .id(documentId)
                    .withJson(inputStream));

            jsonPersonDocumentId = response.id();
            logger.info("JSON example");
            printIndexResponse(response);
        }
    }

    public Person indexPerson(Person person) throws IOException {
        IndexResponse response = indexPersonDocument(person);
        printIndexResponse(response);
        return person;
    }

    private IndexResponse indexPersonDocument(Person person) throws IOException {
        String personId = person.getId();
        if (personId == null || personId.isBlank()) {
            personId = UUID.randomUUID().toString();
            person.setId(personId);
        }
        final String documentId = personId;

        return client.index(i -> i
                .index(indexName)
                .id(documentId)
                .document(person));
    }

    private IndexResponse indexBookDocument(Book book) throws IOException {
        String bookId = book.getId();
        if (bookId == null || bookId.isBlank()) {
            bookId = UUID.randomUUID().toString();
            book.setId(bookId);
        }
        final String documentId = bookId;

        return client.index(i -> i
                .index(booksIndexName)
                .id(documentId)
                .document(book));
    }

    private Book toBook(Map<String, Object> rawBook) {
        Book book = new Book();
        List<Map.Entry<String, Object>> reviewEntries = new ArrayList<>();

        for (Map.Entry<String, Object> entry : rawBook.entrySet()) {
            if (entry.getKey().startsWith("Review")) {
                reviewEntries.add(entry);
                continue;
            }

            book.putField(entry.getKey(), entry.getValue());
        }

        reviewEntries.sort(Comparator.comparingInt(entry -> extractReviewNumber(entry.getKey())));

        if (reviewEntries.isEmpty()) {
            book.setDescription(DEFAULT_BOOK_DESCRIPTION);
            book.setReviews(List.of());
            return book;
        }

        List<String> reviewValues = new ArrayList<>();
        for (Map.Entry<String, Object> entry : reviewEntries) {
            if (entry.getValue() != null) {
                reviewValues.add(entry.getValue().toString());
            }
        }

        if (reviewValues.isEmpty()) {
            book.setDescription(DEFAULT_BOOK_DESCRIPTION);
            book.setReviews(List.of());
            return book;
        }

        book.setDescription(reviewValues.get(0));
        book.setReviews(reviewValues.size() > 1
                ? new ArrayList<>(reviewValues.subList(1, reviewValues.size()))
                : List.of());
        return book;
    }

    private int extractReviewNumber(String reviewKey) {
        String digits = reviewKey.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        return Integer.parseInt(digits);
    }

    public String getSamplePersonDocumentId() {
        return samplePersonDocumentId;
    }

    public String getJsonPersonDocumentId() {
        return jsonPersonDocumentId;
    }

    private void printIndexResponse(IndexResponse response) {
        logger.info("Indexed document id: {}", response.id());
        logger.info("Index: {}", response.index());
        logger.info("Result: {}", response.result());
        logger.info("Version: {}", response.version());
    }
}
