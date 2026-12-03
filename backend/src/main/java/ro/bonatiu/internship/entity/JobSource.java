package ro.bonatiu.internship.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_sources")
@Getter
@Setter
@NoArgsConstructor
public class JobSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // ex: "Remotive", "Manual"

    @Enumerated(EnumType.STRING)
    private SourceType type;

    private String apiUrl;

    private LocalDateTime lastFetchedAt;
}
