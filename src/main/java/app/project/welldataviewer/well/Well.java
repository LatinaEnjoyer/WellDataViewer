package app.project.welldataviewer.well;

import app.project.welldataviewer.field.Field;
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

    // US-06: the field this well belongs to
    @ManyToOne
            Field field;

    // empty constructor for JPA
    public Well() {}

    Well(String name, LocalDate createdAt) {
        this.name = name;
        this.createdAt = createdAt;

    }
}
