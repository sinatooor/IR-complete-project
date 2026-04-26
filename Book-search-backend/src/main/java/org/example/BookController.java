package org.example;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/books")
public class BookController {
    private final ElasticsearchClient client;
    private final String booksIndexName;

    public BookController(
            ElasticsearchClient client,
            @Value("${elasticsearch.index.books}") String booksIndexName) {
        this.client = client;
        this.booksIndexName = booksIndexName;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable String id) throws IOException {
        Map<String, Object> book = new ElasticsearchBookById(client, booksIndexName).getById(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return book;
    }

    @DeleteMapping("/{id}")
    public DeleteDocumentResponse deleteById(@PathVariable String id) throws IOException {
        return new ElasticsearchBookDeleteById(client, booksIndexName).deleteById(id);
    }

    @GetMapping("/search/match/book-name")
    public List<Map<String, Object>> searchMatchByBookName(@RequestParam String name) throws IOException {
        return new ElasticsearchBookMatchQuery(client, booksIndexName).searchMatchByBookName(name);
    }

    @GetMapping("/search/term/book-name")
    public List<Map<String, Object>> searchMatchByBookNameTerm(@RequestParam String name) throws IOException {
        return new ElasticsearchBookTermQuery(client, booksIndexName).searchMatchByBookNameTerm(name);
    }

    @GetMapping("/search/wildcard/book-name")
    public List<Map<String, Object>> searchMatchByBookNameWithWildCard(@RequestParam String query) throws IOException {
        return new ElasticsearchBookWildcardQuery(client, booksIndexName).searchMatchByBookNameWithWildCard(query);
    }

    @GetMapping("/search/match/author-name")
    public List<Map<String, Object>> searchMatchByAuthorName(@RequestParam String name) throws IOException {
        return new ElasticsearchBookMatchQuery(client, booksIndexName).searchMatchByAuthorName(name);
    }

    @GetMapping("/search/term/author-name")
    public List<Map<String, Object>> searchMatchByAuthorNameTerm(@RequestParam String name) throws IOException {
        return new ElasticsearchBookTermQuery(client, booksIndexName).searchMatchByAuthorNameTerm(name);
    }

    @GetMapping("/search/wildcard/author-name")
    public List<Map<String, Object>> searchMatchByAuthorNameWithWildCard(@RequestParam String query) throws IOException {
        return new ElasticsearchBookWildcardQuery(client, booksIndexName).searchMatchByAuthorNameWithWildCard(query);
    }

    @PostMapping("/search/match/any-text-fields")
    public List<Map<String, Object>> searchAnyTextFields(@RequestBody BookSearchRequest request) throws IOException {
        return new ElasticsearchBookMatchQuery(client, booksIndexName).searchAnyTextFields(request);
    }

    @PostMapping("/search/term/any-text-fields")
    public List<Map<String, Object>> searchExactTermAnyTextFields(@RequestBody BookSearchRequest request) throws IOException {
        return new ElasticsearchBookTermQuery(client, booksIndexName).searchExactTermAnyTextFields(request);
    }

    @PostMapping("/search/wildcard/any-text-fields")
    public List<Map<String, Object>> searchMatchAnyTextFieldWithWildCard(@RequestBody BookSearchRequest request) throws IOException {
        return new ElasticsearchBookWildcardQuery(client, booksIndexName).searchMatchAnyTextFieldWithWildCard(request);
    }
}
