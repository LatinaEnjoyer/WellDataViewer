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
    String uwi;

    LocalDate createdAt;
    String country;
    String location;

    // empty constructor for JPA
    public Well() {}

    Well(String name, String uwi, LocalDate createdAt, String country, String location) {
        this.name = name;
        this.uwi = uwi;
        this.createdAt = createdAt;
        this.country = country;
        this.location = location;
    }
}
