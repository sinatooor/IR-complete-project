package org.example;

import java.io.IOException;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/persons")
public class PersonController {
    private final ElasticsearchClient client;
    private final String indexName;
    private final String jsonResource;
    private final String booksIndexName;
    private final String booksJsonResource;

    public PersonController(
            ElasticsearchClient client,
            @Value("${elasticsearch.index}") String indexName,
            @Value("${elasticsearch.json.resource.testperson}") String jsonResource,
            @Value("${elasticsearch.index.books}") String booksIndexName,
            @Value("${elasticsearch.json.resource.testbooks}") String booksJsonResource) {
        this.client = client;
        this.indexName = indexName;
        this.jsonResource = jsonResource;
        this.booksIndexName = booksIndexName;
        this.booksJsonResource = booksJsonResource;
    }

    @PostMapping
    public ResponseEntity<Person> create(@RequestBody CreatePersonRequest request) throws IOException {
        ElasticsearchIndexer indexer = new ElasticsearchIndexer(
                client,
                indexName,
                jsonResource,
                booksIndexName,
                booksJsonResource);
        Person person = indexer.indexPerson(request.toPerson());
        return ResponseEntity.status(HttpStatus.CREATED).body(person);
    }

    @GetMapping("/{id}")
    public Person getById(@PathVariable String id) throws IOException {
        ElasticsearchDocumentById documentById = new ElasticsearchDocumentById(client, indexName);
        Person person = documentById.getPersonById(id);

        if (person == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Person not found");
        }

        return person;
    }

    @DeleteMapping("/{id}")
    public DeleteDocumentResponse deleteById(@PathVariable String id) throws IOException {
        ElasticsearchDeleteById deleteById = new ElasticsearchDeleteById(client, indexName);
        return deleteById.deletePersonById(id);
    }

    @GetMapping("/search/match")
    public List<Person> searchMatch(@RequestParam String name) throws IOException {
        return new ElasticsearchMatchQuery(client, indexName).searchByFullName(name);
    }

    @GetMapping("/search/term")
    public List<Person> searchTerm(@RequestParam String name) throws IOException {
        return new ElasticsearchTermQuery(client, indexName).searchByFullName(name);
    }

    @GetMapping("/search/range")
    public List<Person> searchRange(@RequestParam double minAge, @RequestParam double maxAge) throws IOException {
        return new ElasticsearchRangeQuery(client, indexName).searchByAgeRange(minAge, maxAge);
    }

    @GetMapping("/search/complex/range")
    public List<Person> searchComplexRange(@RequestParam double minAge, @RequestParam double maxAge) throws IOException {
        return new ElasticsearchComplexQuery(client, indexName).searchByAgeRangeWithBoolQuery(minAge, maxAge);
    }

    @GetMapping("/search/complex/match")
    public List<Person> searchComplexMatch(@RequestParam String name) throws IOException {
        return new ElasticsearchComplexQuery(client, indexName).searchByFullNameWithMatchQuery(name);
    }

    @GetMapping("/search/complex/wildcard")
    public List<Person> searchComplexWildcard(@RequestParam String query) throws IOException {
        return new ElasticsearchComplexQuery(client, indexName).searchByWildcardName(query);
    }
}
