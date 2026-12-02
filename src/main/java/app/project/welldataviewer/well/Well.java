package app.project.welldataviewer.well;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Well {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String name;
    String uwi;

    LocalDateTime createdAt;
    String country;
    String location;

    // empty constructor for JPA
    public Well() {}

    Well(String name, String uwi, LocalDateTime createdAt, String country, String location) {
        this.name = name;
        this.uwi = uwi;
        this.createdAt = createdAt;
        this.country = country;
        this.location = location;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
