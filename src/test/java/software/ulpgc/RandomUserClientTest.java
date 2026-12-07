package software.ulpgc;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.api.RandomUserClient;
import software.ulpgc.dto.User;
import software.ulpgc.io.JsonSummaryWriter;
import software.ulpgc.summary.UserSummarizer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RandomUserClientTest {

    private static final String SAMPLE = """
            {"results": [
              {"gender": "female", "name": {"title": "Ms", "first": "Ana", "last": "Pérez"},
               "location": {"city": "Madrid", "country": "Spain"}, "nat": "ES"},
              {"gender": "male", "name": {"title": "Mr", "first": "Luis", "last": "García"},
               "location": {"city": "Lyon", "country": "France"}, "nat": "FR"}
            ]}
            """;

    private static final String EXPECTED = """
            {"gender": "female", "names": ["Ana Pérez"], "total": 1}
            """;

    private static final Duration TIMEOUT = Duration.ofMillis(500);

    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/ok", exchange -> respond(exchange, 200, SAMPLE));
        server.createContext("/error", exchange -> respond(exchange, 500, "{\"error\": \"server down\"}"));
        server.createContext("/invalid", exchange -> respond(exchange, 200, "{ this is not json"));
        server.createContext("/no-results", exchange -> respond(exchange, 200, "{\"info\": {}}"));
        server.createContext("/slow", exchange -> {
            sleep(2000);
            respond(exchange, 200, SAMPLE);
        });
        server.start();
        baseUrl = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void knownResponseGivesExpectedJson() throws IOException, InterruptedException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        List<User> users = clientFor("/ok").fetchUsers();
        new JsonSummaryWriter().write(new UserSummarizer("female").summarize(users), output);

        String json = output.toString(StandardCharsets.UTF_8);
        assertEquals(JsonParser.parseString(EXPECTED), JsonParser.parseString(json));
    }

    @Test
    void httpErrorIsReported() {
        IOException e = assertThrows(IOException.class, () -> clientFor("/error").fetchUsers());
        assertEquals("Service responded with status 500", e.getMessage());
    }

    @Test
    void invalidJsonIsReported() {
        assertThrows(JsonParseException.class, () -> clientFor("/invalid").fetchUsers());
    }

    @Test
    void responseWithoutResultsIsReported() {
        assertThrows(JsonParseException.class, () -> clientFor("/no-results").fetchUsers());
    }

    @Test
    void slowServerGivesTimeout() {
        assertThrows(HttpTimeoutException.class, () -> clientFor("/slow").fetchUsers());
    }

    @Test
    void stoppedServerGivesConnectionError() {
        RandomUserClient client = clientFor("/ok");
        server.stop(0);
        assertThrows(ConnectException.class, client::fetchUsers);
    }

    private RandomUserClient clientFor(String path) {
        return new RandomUserClient(URI.create(baseUrl + path), TIMEOUT);
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}