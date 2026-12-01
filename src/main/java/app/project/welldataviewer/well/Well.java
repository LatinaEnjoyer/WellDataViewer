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


    @Size(max = 100)
    @Column(length = 100)
    String field;


    LocalDate createdAt;

    // empty constructor for JPA
    public Well() {}

    Well(String name, String field, LocalDate createdAt) {
        this.name = name;
        this.field = field;
        this.createdAt = createdAt;
    }
    void updateMetaData(String name,String field){
        this.name=name;
        this.field=field;
    }
}
