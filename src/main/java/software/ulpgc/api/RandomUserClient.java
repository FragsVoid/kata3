package software.ulpgc.api;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.dto.RandomUserResponse;
import software.ulpgc.dto.User;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class RandomUserClient implements UserReader {

    private final URI uri;
    private final Duration timeout;
    private final HttpClient client;
    private final Gson gson = new Gson();

    public RandomUserClient(URI uri, Duration timeout) {
        this.uri = uri;
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public List<User> fetchUsers() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new IOException("Service responded with status " + response.statusCode());
        }

        return parse(response.body());
    }

    private List<User> parse(String body) {
        RandomUserResponse response = gson.fromJson(body, RandomUserResponse.class);

        if (response == null || response.results() == null) {
            throw new JsonParseException("Could not find any results");
        }

        return response.results();
    }
}
