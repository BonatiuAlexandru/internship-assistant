package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.bonatiu.internship.dto.UserRequest;
import ro.bonatiu.internship.dto.UserSkillRequest;
import ro.bonatiu.internship.entity.Skill;
import ro.bonatiu.internship.entity.User;
import ro.bonatiu.internship.entity.UserSkill;
import ro.bonatiu.internship.exception.NotFoundException;
import ro.bonatiu.internship.repository.UserRepository;
import ro.bonatiu.internship.repository.UserSkillRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final SkillService skillService;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilizatorul cu id " + id + " nu există"));
    }

    public User create(UserRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(u -> {
            throw new IllegalStateException("Există deja un cont cu emailul " + request.email());
        });
        if (request.password() == null) {
            throw new IllegalStateException("Parola este obligatorie la creare");
        }
        User user = new User();
        copyFields(request, user);
        return userRepository.save(user);
    }

    public User update(Long id, UserRequest request) {
        User user = findById(id);
        copyFields(request, user);
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = findById(id);
        userSkillRepository.deleteByUserId(id); // întâi legăturile, apoi utilizatorul
        userRepository.delete(user);
    }

    // ---- competențele utilizatorului (tabelul user_skills) ----

    public List<UserSkill> getSkills(Long userId) {
        findById(userId);
        return userSkillRepository.findByUserId(userId);
    }

    public UserSkill addSkill(Long userId, UserSkillRequest request) {
        User user = findById(userId);
        Skill skill = skillService.findById(request.skillId());
        // dacă o are deja, doar actualizăm nivelul
        UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(userId, skill.getId())
                .orElseGet(UserSkill::new);
        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setLevel(request.level());
        return userSkillRepository.save(userSkill);
    }

    public void removeSkill(Long userId, Long skillId) {
        UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(userId, skillId)
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu are această competență"));
        userSkillRepository.delete(userSkill);
    }

    private void copyFields(UserRequest request, User user) {
        user.setName(request.name());
        user.setEmail(request.email());
        user.setCity(request.city());
        if (request.acceptsRemote() != null) {
            user.setAcceptsRemote(request.acceptsRemote());
        }
        if (request.password() != null) {
            user.setPasswordHash(hash(request.password()));
        }
    }

    // Nu salvăm niciodată parola în clar. SHA-256 e suficient pentru un proiect de facultate;
    // într-o aplicație reală am folosi BCrypt (Spring Security).
    private String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
