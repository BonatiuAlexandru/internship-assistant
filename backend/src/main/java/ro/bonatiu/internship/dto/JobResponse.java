package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.Job;
import ro.bonatiu.internship.entity.JobLevel;

import java.time.LocalDate;
import java.util.List;

public record JobResponse(
        Long id,
        String title,
        Long companyId,
        String companyName,
        String source,
        String url,
        String location,
        boolean remote,
        JobLevel level,
        String description,
        boolean open,
        LocalDate deadline,
        List<String> skills
) {
    public static JobResponse from(Job job, List<String> skills) {
        return new JobResponse(job.getId(), job.getTitle(), job.getCompany().getId(),
                job.getCompany().getName(), job.getSource().getName(), job.getUrl(),
                job.getLocation(), job.isRemote(), job.getLevel(), job.getDescription(),
                job.isOpen(), job.getDeadline(), skills);
    }
}
