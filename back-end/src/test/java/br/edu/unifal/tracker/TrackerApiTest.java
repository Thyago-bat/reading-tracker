package br.edu.unifal.tracker;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TrackerApiTest {
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final ObjectMapper JSON = new ObjectMapper();
    private static ConfigurableApplicationContext server;

    @TempDir
    static Path data;

    @BeforeAll
    static void startServer() {
        server = start(data.resolve("api"));
    }

    @AfterAll
    static void stopServer() {
        if (server != null) server.close();
    }

    @Test
    void servesInterfaceAndSeedUsingOriginalShapes() throws Exception {
        assertThat(send(server, "GET", "/", null, 200)).contains("Reading Tracker", "js/store.js");
        assertThat(call("GET", "/countries", null, 200).size()).isEqualTo(27);
        assertThat(call("GET", "/themes", null, 200).size()).isGreaterThanOrEqualTo(135);
        assertThat(call("GET", "/authors", null, 200).size()).isGreaterThanOrEqualTo(101);
        assertThat(call("GET", "/books", null, 200).size()).isGreaterThanOrEqualTo(143);
        JsonNode log = call("GET", "/readings", null, 200);
        assertThat(log.size()).isGreaterThanOrEqualTo(143);
        int previousYear = Integer.MAX_VALUE;
        long previousId = 0;
        for (JsonNode reading : log) {
            int year = reading.get("yearRead").asInt(Integer.MIN_VALUE);
            long id = id(reading);
            assertThat(year).isLessThanOrEqualTo(previousYear);
            if (year == previousYear) assertThat(id).isGreaterThan(previousId);
            previousYear = year;
            previousId = id;
        }
    }

    @Test
    void diagnosesLinkedAuthorsDuplicatesAndInvalidFields() throws Exception {
        String authors = "/authors";
        long author = id(call("POST", authors, """
                {"name":"Test Author","birthDate":"2000-01-01"}
                """, 201));
        String path = authors + "/" + author;
        assertField(call("PUT", path, """
                {"name":"Test Author","birthDate":"2000-01-01","deathDate":"2000-01-01"}
                """, 400), "deathDate");
        assertField(call("PUT", path, """
                {"name":"Test Author","birthDate":"2020-02-30"}
                """, 400), "birthDate");
        assertField(call("POST", authors, """
                {"name":"Other Name","countryId":999999}
                """, 400), "countryId");
        assertThat(call("POST", authors, """
                {"name":" TEST AUTHOR "}
                """, 409).get("message").asString()).contains("already exists");
        call("POST", "/themes", """
                {"name":"Testing Theme"}
                """, 201);
        call("POST", "/themes", """
                {"name":"testing theme"}
                """, 409);

        long book = id(call("POST", "/books", """
                {"title":"Linked Book","authorIds":[%d]}
                """.formatted(author), 201));
        assertThat(call("DELETE", path, null, 409).get("message").asString()).contains("Linked Book");
        call("DELETE", "/books/" + book, null, 204);
        call("DELETE", path, null, 204);
        call("GET", path, null, 404);
    }

    @Test
    void validatesTheWholeBookFormBeforeSavingAndCascadesReadings() throws Exception {
        String bookInput = """
                {"title":"Atomic Book","publicationYear":-429,
                "newAuthors":["Autora Teste","autora teste"],"newThemes":["Atomic Theme","atomic theme"],
                "firstReading":{"status":"Read","yearRead":%d,"grade":0}}
                """;
        assertField(call("POST", "/books", bookInput.formatted(-430), 400), "firstReading.yearRead");
        assertThat(call("GET", "/books", null, 200).toString()).doesNotContain("Atomic Book");
        assertThat(call("GET", "/authors", null, 200).toString()).doesNotContain("Autora Teste");
        assertThat(call("GET", "/themes", null, 200).toString()).doesNotContain("Atomic Theme");
        assertField(call("POST", "/books", """
                {"title":"Invalid New Author","newAuthors":[" "]}
                """, 400), "newAuthors[0]");
        assertField(call("POST", "/books", """
                {"title":"Invalid Book","publicationYear":0,"form":"Romance"}
                """, 400), "publicationYear");
        assertField(call("POST", "/books", """
                {"title":"Invalid Book","publicationYear":1900.5}
                """, 400), "publicationYear");

        JsonNode created = call("POST", "/books", bookInput.formatted(2025), 201);
        assertThat(created.get("authorIds").size()).isEqualTo(1);
        long author = created.get("authorIds").get(0).asLong();
        assertThat(call("GET", "/authors/" + author, null, 200).get("name").asString())
                .isEqualTo("Autora Teste");
        assertThat(created.get("themeIds").size()).isEqualTo(1);
        String book = "/books/" + id(created);
        JsonNode updated = call("PUT", book, """
                {"title":"Atomic Book","publicationYear":-429,"authorIds":[%d],"newAuthors":[" AUTORA TESTE "],
                "themeIds":[%d],"newThemes":["Atomic Theme"]}
                """.formatted(author, created.get("themeIds").get(0).asLong()), 200);
        assertThat(updated.get("authorIds")).isEqualTo(created.get("authorIds"));
        assertThat(updated.get("themeIds")).isEqualTo(created.get("themeIds"));
        String bookReadings = book + "/readings";
        JsonNode first = call("GET", bookReadings, null, 200).get(0);
        assertThat(first.get("grade").asDouble()).isZero();
        long reread = id(call("POST", bookReadings, """
                {"status":"Read","yearRead":2026,"grade":9.5}
                """, 201));
        assertThat(call("GET", bookReadings, null, 200).size()).isEqualTo(2);
        call("DELETE", book, null, 204);
        call("GET", book, null, 404);
        call("GET", bookReadings, null, 404);
        call("DELETE", "/readings/" + reread, null, 404);
        call("DELETE", "/readings/" + id(first), null, 404);
    }

    @Test
    void enforcesReadingRulesAndPreservesWishlistDetails() throws Exception {
        long book = id(call("POST", "/books", """
                {"title":"Workflow Book","publicationYear":2000}
                """, 201));
        String bookReadings = "/books/" + book + "/readings";
        assertField(call("POST", bookReadings, """
                {"status":"Read"}
                """, 400), "yearRead");
        assertField(call("POST", bookReadings, """
                {"status":"Read","yearRead":2025,"grade":9.25}
                """, 400), "grade");
        assertField(call("POST", bookReadings, """
                {"status":"Reading","priority":"Low"}
                """, 400), "priority");
        assertField(call("POST", bookReadings, """
                {"status":"Abandoned","yearRead":9999}
                """, 400), "yearRead");

        long reading = id(call("POST", bookReadings, """
                {"status":"Want to read","priority":"High","recommendedBy":"A friend","notes":"Keep this"}
                """, 201));
        String path = "/readings/" + reading;
        JsonNode updated = call("PUT", path, """
                {"status":"Read","yearRead":2026,"grade":10,"priority":"High"}
                """, 200);
        assertThat(updated.get("priority").isNull()).isTrue();
        assertThat(updated.get("recommendedBy").asString()).isEqualTo("A friend");
        assertThat(updated.get("notes").asString()).isEqualTo("Keep this");
        assertField(call("PUT", path, """
                {"status":"Paused","yearRead":2026}
                """, 400), "yearRead");
        call("PUT", path, """
                {"status":"Paused"}
                """, 200);
        call("DELETE", path, null, 204);
    }

    @Test
    void keepsDataAcrossRestartAndRebuildsEveryRelationshipOnReset() throws Exception {
        Path database = data.resolve("restart");
        long originalBook;
        long addedBook;
        try (var first = start(database)) {
            originalBook = id(request(first, "GET", "/books", null, 200).get(0));
            addedBook = id(request(first, "POST", "/books", """
                    {"title":"Survives Restart","firstReading":{"status":"Reading"}}
                    """, 201));
        }
        try (var second = start(database)) {
            assertThat(request(second, "GET", "/books/" + addedBook, null, 200)
                    .get("title").asString()).isEqualTo("Survives Restart");
            assertThat(request(second, "GET", "/books/" + addedBook + "/readings", null, 200).size())
                    .isEqualTo(1);
            request(second, "POST", "/reset", null, 204);
            request(second, "GET", "/books/" + addedBook, null, 404);
            JsonNode books = request(second, "GET", "/books", null, 200);
            JsonNode countries = request(second, "GET", "/countries", null, 200);
            JsonNode authors = request(second, "GET", "/authors", null, 200);
            JsonNode themes = request(second, "GET", "/themes", null, 200);
            JsonNode readings = request(second, "GET", "/readings", null, 200);
            assertThat(books.size()).isEqualTo(143);
            assertThat(countries.size()).isEqualTo(27);
            assertThat(authors.size()).isEqualTo(101);
            assertThat(authors.get(0).get("birthDate").asString()).isEqualTo("1799-06-06");
            assertThat(authors.get(0).get("deathDate").asString()).isEqualTo("1837-02-10");
            assertThat(themes.size()).isEqualTo(135);
            assertThat(readings.size()).isEqualTo(143);
            assertThat(id(books.get(0))).isGreaterThan(originalBook);
            assertThat(books.get(0).get("title").asString()).isEqualTo("Dom Quixote (adaptação)");
            Set<Long> countryIds = ids(countries);
            Set<Long> authorIds = ids(authors);
            Set<Long> themeIds = ids(themes);
            Set<Long> bookIds = ids(books);
            for (JsonNode author : authors) {
                if (!author.get("countryId").isNull()) {
                    assertThat(countryIds).contains(author.get("countryId").asLong());
                }
            }
            for (JsonNode book : books) {
                for (JsonNode author : book.get("authorIds")) assertThat(authorIds).contains(author.asLong());
                for (JsonNode theme : book.get("themeIds")) assertThat(themeIds).contains(theme.asLong());
            }
            for (JsonNode reading : readings) assertThat(bookIds).contains(reading.get("bookId").asLong());
            assertThat(request(second, "GET", "/books/" + id(books.get(0)) + "/readings", null, 200)
                    .get(0).get("yearRead").asInt()).isEqualTo(2021);
        }
    }

    private static Set<Long> ids(JsonNode list) {
        Set<Long> ids = new HashSet<>();
        for (JsonNode item : list) ids.add(id(item));
        return ids;
    }

    private static long id(JsonNode item) {
        return item.get("id").asLong();
    }

    private static void assertField(JsonNode problem, String field) {
        assertThat(problem.get("status").asInt()).isEqualTo(400);
        assertThat(problem.get("message").asString()).isNotBlank();
        Set<String> fields = new HashSet<>();
        for (JsonNode error : problem.get("errors")) fields.add(error.get("field").asString());
        assertThat(fields).contains(field);
    }

    private static ConfigurableApplicationContext start(Path file) {
        return new SpringApplicationBuilder(ReadingTrackerApplication.class).run("--server.port=0",
                "--spring.datasource.url=jdbc:h2:file:" + file.toString().replace('\\', '/'),
                "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }

    private static JsonNode call(String method, String path, String body, int status) throws Exception {
        return request(server, method, path, body, status);
    }

    private static JsonNode request(ConfigurableApplicationContext context, String method,
                                    String path, String body, int status) throws Exception {
        String json = send(context, method, "/api" + path, body, status);
        return json.isEmpty() ? null : JSON.readTree(json);
    }

    private static String send(ConfigurableApplicationContext context, String method,
                               String path, String body, int status) throws Exception {
        int port = ((WebServerApplicationContext) context).getWebServer().getPort();
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build();
        var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).as("%s %s: %s", method, path, response.body()).isEqualTo(status);
        return response.body();
    }
}
