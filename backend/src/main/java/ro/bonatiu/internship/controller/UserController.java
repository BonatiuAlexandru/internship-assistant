package ro.bonatiu.internship.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.UserRequest;
import ro.bonatiu.internship.dto.UserResponse;
import ro.bonatiu.internship.dto.UserSkillRequest;
import ro.bonatiu.internship.dto.UserSkillResponse;
import ro.bonatiu.internship.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> getAll() {
        return userService.findAll().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return UserResponse.from(userService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return UserResponse.from(userService.create(request));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return UserResponse.from(userService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    // ---- competențele unui utilizator: /api/users/1/skills ----

    @GetMapping("/{id}/skills")
    public List<UserSkillResponse> getSkills(@PathVariable Long id) {
        return userService.getSkills(id).stream().map(UserSkillResponse::from).toList();
    }

    @PostMapping("/{id}/skills")
    @ResponseStatus(HttpStatus.CREATED)
    public UserSkillResponse addSkill(@PathVariable Long id, @Valid @RequestBody UserSkillRequest request) {
        return UserSkillResponse.from(userService.addSkill(id, request));
    }

    @DeleteMapping("/{id}/skills/{skillId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSkill(@PathVariable Long id, @PathVariable Long skillId) {
        userService.removeSkill(id, skillId);
    }
}
