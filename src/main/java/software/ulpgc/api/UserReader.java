package software.ulpgc.api;

import software.ulpgc.dto.User;

import java.io.IOException;
import java.util.List;

public interface UserReader {

    List<User> fetchUsers() throws IOException, InterruptedException;
}
