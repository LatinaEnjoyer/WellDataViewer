package app.project.welldataviewer.well;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
class Well {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true)
    String name;

    LocalDate createdAt;


    // empty constructor for JPA
    public Well() {}

    Well(String name, LocalDate createdAt) {
        this.name = name;
        this.createdAt = createdAt;

    }
}
