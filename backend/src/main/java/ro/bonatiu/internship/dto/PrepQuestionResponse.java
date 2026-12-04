package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.PrepQuestion;

public record PrepQuestionResponse(Long id, String question, String tip, String topic) {
    public static PrepQuestionResponse from(PrepQuestion q) {
        return new PrepQuestionResponse(q.getId(), q.getQuestion(), q.getTip(), q.getTopic());
    }
}
