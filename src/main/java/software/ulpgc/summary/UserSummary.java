package software.ulpgc.summary;

import java.util.List;

public record UserSummary(String gender, List<String> names, int total) {
}
