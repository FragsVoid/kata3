package software.ulpgc.summary;

import java.util.Map;

public record CountrySummary(Map<String, Integer> countries, int total) {
}
