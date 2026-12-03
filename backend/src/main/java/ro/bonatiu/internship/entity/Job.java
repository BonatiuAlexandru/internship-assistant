package ro.bonatiu.internship.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(optional = false)
    @JoinColumn(name = "source_id")
    private JobSource source;

    private String externalId; // id-ul jobului la sursă, ca să nu-l importăm de două ori

    private String url;

    private String location;

    private boolean remote;

    @Enumerated(EnumType.STRING)
    private JobLevel level = JobLevel.UNKNOWN;

    @Column(columnDefinition = "TEXT")
    private String description;

    private boolean open = true;

    private LocalDateTime postedAt;

    private LocalDate deadline;

    private LocalDateTime createdAt = LocalDateTime.now();
}
