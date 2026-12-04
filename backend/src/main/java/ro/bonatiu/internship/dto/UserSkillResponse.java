package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.UserSkill;

public record UserSkillResponse(Long skillId, String skillName, int level) {
    public static UserSkillResponse from(UserSkill us) {
        return new UserSkillResponse(us.getSkill().getId(), us.getSkill().getName(), us.getLevel());
    }
}
