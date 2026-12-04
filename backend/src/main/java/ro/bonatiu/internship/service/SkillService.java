package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ro.bonatiu.internship.dto.SkillRequest;
import ro.bonatiu.internship.entity.Skill;
import ro.bonatiu.internship.exception.NotFoundException;
import ro.bonatiu.internship.repository.SkillRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;

    public List<Skill> findAll() {
        return skillRepository.findAll();
    }

    public Skill findById(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Competența cu id " + id + " nu există"));
    }

    public Skill create(SkillRequest request) {
        skillRepository.findByNameIgnoreCase(request.name()).ifPresent(s -> {
            throw new IllegalStateException("Competența " + request.name() + " există deja");
        });
        Skill skill = new Skill();
        skill.setName(request.name());
        skill.setCategory(request.category());
        return skillRepository.save(skill);
    }

    public Skill update(Long id, SkillRequest request) {
        Skill skill = findById(id);
        skill.setName(request.name());
        skill.setCategory(request.category());
        return skillRepository.save(skill);
    }

    public void delete(Long id) {
        skillRepository.delete(findById(id));
    }
}
