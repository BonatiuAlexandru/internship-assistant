package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.User;

import java.time.LocalDateTime;

// Ce trimite serverul înapoi despre un utilizator. Fără parolă!
public record UserResponse(
        Long id,
        String name,
        String email,
        String city,
        boolean acceptsRemote,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getCity(), user.isAcceptsRemote(), user.getCreatedAt());
    }
}
