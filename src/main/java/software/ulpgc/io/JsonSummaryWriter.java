package software.ulpgc.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.summary.CountrySummary;
import software.ulpgc.summary.UserSummary;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public class JsonSummaryWriter {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    public void write(UserSummary userSummary, OutputStream outputStream) throws IOException {
        Writer writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
        gson.toJson(userSummary, writer);
        writer.flush();
    }

    public void write(CountrySummary countrySummary, OutputStream outputStream) throws IOException {
        Writer writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
        gson.toJson(countrySummary, writer);
        writer.flush();
    }
}