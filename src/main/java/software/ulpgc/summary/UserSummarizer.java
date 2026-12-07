package software.ulpgc.summary;

import software.ulpgc.dto.User;

import java.util.List;

public class UserSummarizer {

    private final String gender;

    public UserSummarizer(String gender) {
        this.gender = gender;
    }

    public UserSummary summarize(List<User> users) {
        List<String> names = users.stream()
                .filter(user -> gender.equals(user.gender()))
                .filter(this::hasName)
                .map(user -> user.name().first() + " " + user.name().last())
                .toList();

        return new UserSummary(gender, names, names.size());
    }

    private boolean hasName(User user) {
        return user.name() != null
                && user.name().first() != null
                && user.name().last() != null;
    }
}