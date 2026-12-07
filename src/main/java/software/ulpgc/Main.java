package software.ulpgc;

import com.google.gson.JsonParseException;
import software.ulpgc.api.RandomUserClient;
import software.ulpgc.api.UserReader;
import software.ulpgc.dto.User;
import software.ulpgc.io.JsonSummaryWriter;
import software.ulpgc.summary.CountrySummarizer;
import software.ulpgc.summary.UserSummarizer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Main {

    private static final String SERVICE_URL = "https://randomuser.me/api/?results=20&seed=ulpgc&inc=gender,name,location,nat";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final Path OUTPUT_FILE = Path.of("output", "users.json");

    static void main() {
        UserReader reader = new RandomUserClient(URI.create(SERVICE_URL), TIMEOUT);
        CountrySummarizer summarizer = new CountrySummarizer();
        JsonSummaryWriter writer = new JsonSummaryWriter();

        try {
            List<User> users = reader.fetchUsers();

            Files.createDirectories(OUTPUT_FILE.getParent());

            try (OutputStream output = Files.newOutputStream(OUTPUT_FILE)) {
                writer.write(summarizer.summarize(users), output);
            }
            System.out.println("Summary written to: " + OUTPUT_FILE);
        } catch (IOException e) {
            System.err.println("Could not get users: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Interrupted.");
        } catch (JsonParseException e) {
            System.err.println("Invalid JSON: " + e.getMessage());
        }
    }
}