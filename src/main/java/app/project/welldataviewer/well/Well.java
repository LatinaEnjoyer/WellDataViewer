package app.project.welldataviewer.well;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Entity
public class Well {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @NotBlank
    @Column(unique = true)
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

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
