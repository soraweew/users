package dev.soraweew.users.controller;

import dev.soraweew.users.exception.UserNotFoundException;
import dev.soraweew.users.model.User;
import dev.soraweew.users.request.UserRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final List<User> users = new ArrayList<>();

    public UserController() {
        initializeUsers();
    }

    private void initializeUsers() {
        users.addAll(List.of(
                new User(1, "Leanne Graham", "Bret", "Sincere@april.biz",
                        "1-770-736-8031 x56442", "hildegard.org"),
                new User(2, "Ervin Howell", "Antonette", "Shanna@melissa.tv",
                        "010-692-6593 x09125", "anastasia.net"),
                new User(3, "Clementine Bauch", "Samantha", "Nathan@yesenia.net",
                        "1-463-123-4447", "ramiro.info")
        ));
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping
    public List<User> getUsers() {
        return users;
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{userId}")
    public User getUserById(@PathVariable @Min(value = 1) long userId) {
        return users.stream()
                .filter(user -> user.getId() == userId)
                .findFirst()
                .orElseThrow(() -> new UserNotFoundException("User not found - " + userId));
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public void createUser(@Valid @RequestBody UserRequest userRequest) {
        long id = users.isEmpty() ? 1 : users.getLast().getId() + 1;

        User user = convertToUser(id, userRequest);

        users.add(user);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{userId}")
    public User updateUser(@PathVariable @Min(value = 1) long userId, @Valid @RequestBody UserRequest userRequest) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == userId) {
                User updatedUser = convertToUser(userId, userRequest);
                users.set(i, updatedUser);
                return updatedUser;
            }
        }

        throw new UserNotFoundException("User not found - " + userId);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{userId}")
    public void deleteUser(@PathVariable @Min(value = 1) long userId) {
        users.stream()
                .filter(user -> user.getId() == userId)
                .findFirst()
                .orElseThrow(() -> new UserNotFoundException("User not found - " + userId));

        users.removeIf(user -> user.getId() == userId);
    }

    private User convertToUser(long id, UserRequest userRequest) {
        return new User(
                id,
                userRequest.getName(),
                userRequest.getUsername(),
                userRequest.getEmail(),
                userRequest.getPhone(),
                userRequest.getWebsite()
        );
    }
}
