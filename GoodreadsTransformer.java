import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

public class GoodreadsTransformer {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {

        String inputFile = "data/input/goodreads_books_mystery_thriller_crime.json.gz";
        String outputFile = "data/output/goodreads_books_mystery_thriller_crime.ndjson";

        String authorFile = "data/input/goodreads_book_authors.json.gz";
        Map<String, String> authorMap = loadAuthors(authorFile);

        try (
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    new GZIPInputStream(Files.newInputStream(Paths.get(inputFile))))
            );
            BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))
        ) {

            String line;

            while ((line = reader.readLine()) != null) {

                JsonNode book = mapper.readTree(line);

                String doc =
                    "{"
                        + "\"book_id\":" + intVal(book.get("book_id")) + ","
                        + "\"title\":" + str(book.get("title")) + ","

                        + "\"isbn\":" + str(book.get("isbn")) + ","
                        + "\"isbn13\":" + str(book.get("isbn13")) + ","
                        + "\"asin\":" + str(book.get("asin")) + ","
                        + "\"kindle_asin\":" + str(book.get("kindle_asin")) + ","

                        + "\"average_rating\":" + doubleVal(book.get("average_rating")) + ","
                        + "\"ratings_count\":" + intVal(book.get("ratings_count")) + ","
                        + "\"text_reviews_count\":" + intVal(book.get("text_reviews_count")) + ","

                        + "\"num_pages\":" + intVal(book.get("num_pages")) + ","
                        + "\"publication_year\":" + intVal(book.get("publication_year")) + ","
                        + "\"publication_month\":" + intVal(book.get("publication_month")) + ","
                        + "\"publication_day\":" + intVal(book.get("publication_day")) + ","

                        + "\"publisher\":" + str(book.get("publisher")) + ","
                        + "\"format\":" + str(book.get("format")) + ","

                        + "\"country_code\":" + str(book.get("country_code")) + ","
                        + "\"language_code\":" + str(book.get("language_code")) + ","

                        + "\"is_ebook\":" + boolVal(book.get("is_ebook")) + ","

                        + "\"description\":" + str(book.get("description")) + ","
                        + "\"image_url\":" + str(book.get("image_url")) + ","

                        + "\"authors\":" + authors(book.get("authors"), authorMap) + ","
                        + "\"tags\":" + shelves(book.get("popular_shelves")) + ","

                        + "\"series\":" + series(book.get("series")) + ","
                        + "\"similar_books\":" + similarBooks(book.get("similar_books"))
                    + "}";

                writer.write(doc);
                writer.newLine();
            }
        }

        System.out.println("Done → output/goodreads.ndjson");
    }

    // ---------------- helpers ----------------

    private static Map<String, String> loadAuthors(String authorFile) throws Exception {
    Map<String, String> authorMap = new HashMap<>();

    try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                new GZIPInputStream(Files.newInputStream(Paths.get(authorFile)))))) {

        String line;
        while ((line = reader.readLine()) != null) {
            JsonNode node = mapper.readTree(line);
            String id = node.path("author_id").asText();
            String name = node.path("name").asText();
            if (!id.isEmpty()) {
                authorMap.put(id, name);
            }
        }
    }
    return authorMap;
    }

    private static String str(JsonNode n) {
        if (n == null || n.isNull()) return "null";
        return "\"" + n.asText().replace("\"", "\\\"") + "\"";
    }

    private static String intVal(JsonNode n) {
        try {
            return (n == null || n.isNull()) ? "null" : String.valueOf(n.asInt());
        } catch (Exception e) {
            return "null";
        }
    }

    private static String doubleVal(JsonNode n) {
        try {
            return (n == null || n.isNull()) ? "null" : String.valueOf(n.asDouble());
        } catch (Exception e) {
            return "null";
        }
    }

    private static String boolVal(JsonNode n) {
        return (n != null && "true".equals(n.asText())) ? "true" : "false";
    }

    private static String authors(JsonNode node, Map<String, String> authorMap) {
        if (node == null || !node.isArray()) return "[]";

        StringBuilder sb = new StringBuilder("[");
        for (JsonNode a : node) {
            String id = a.path("author_id").asText();
            String name = authorMap.getOrDefault(id, id); // fall back to id if name not found
            sb.append("\"").append(name.replace("\"", "\\\"")).append("\",");
        }
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        sb.append("]");
        return sb.toString();
    }

    private static String shelves(JsonNode node) {
        if (node == null || !node.isArray()) return "[]";

        StringBuilder sb = new StringBuilder("[");
        for (JsonNode s : node) {
            sb.append("\"").append(s.path("name").asText()).append("\",");
        }
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        sb.append("]");
        return sb.toString();
    }

    private static String series(JsonNode node) {
    if (node == null || !node.isArray()) return "[]";

    StringBuilder sb = new StringBuilder("[");
    for (JsonNode s : node) {
        sb.append("\"").append(s.asText()).append("\",");
    }
    if (sb.length() > 1) sb.setLength(sb.length() - 1);
    sb.append("]");
    return sb.toString();
    }

    private static String similarBooks(JsonNode node) {
    if (node == null || !node.isArray()) return "[]";

    StringBuilder sb = new StringBuilder("[");
    for (JsonNode s : node) {
        sb.append("\"").append(s.asText()).append("\",");
    }
    if (sb.length() > 1) sb.setLength(sb.length() - 1);
    sb.append("]");
    return sb.toString();
    }

}