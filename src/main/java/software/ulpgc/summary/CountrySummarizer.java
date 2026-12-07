package software.ulpgc.summary;

import software.ulpgc.dto.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CountrySummarizer {

    public CountrySummary summarize(List<User> users) {

        Map<String, Integer> countries = new HashMap<>();
        int total = 0;

        for (User user : users) {
            if (!hasCountry(user)) continue;

            countries.put(user.location().country(), countries.getOrDefault(user.location().country(), 0) + 1);
            total++;
        }

        return new CountrySummary(countries, total);
    }


    private boolean hasCountry(User user) {
        return user.location() != null &&
                user.location().country() != null;
    }
}
