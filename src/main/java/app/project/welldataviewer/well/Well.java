package app.project.welldataviewer.well;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
class Well {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @NotBlank
    @Size(max =100)
    @Column(unique = true, nullable = false, length = 100)
    String name;


    LocalDate createdAt;

    // empty constructor for JPA
    public Well() {}

    Well(String name, LocalDate createdAt) {
        this.name = name;
        this.createdAt = createdAt;
    }
    void updateMetaData(String name){
        this.name=name;
    }
}
