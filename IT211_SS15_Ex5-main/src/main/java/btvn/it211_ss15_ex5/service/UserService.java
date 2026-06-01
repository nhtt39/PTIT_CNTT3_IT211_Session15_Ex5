package btvn.it211_ss15_ex5.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    private final PasswordEncoder passwordEncoder;

    // Lưu tạm user trong bộ nhớ: username -> encodedPassword
    private final Map<String, String> users = new ConcurrentHashMap<>();

    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return false;
        }

        if (users.containsKey(username)) {
            return false;
        }

        String encodedPassword = passwordEncoder.encode(password);
        users.put(username, encodedPassword);

        return true;
    }

    public boolean existsByUsername(String username) {
        return users.containsKey(username);
    }

    public boolean login(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return false;
        }

        String encodedPassword = users.get(username);

        if (encodedPassword == null) {
            return false;
        }

        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}