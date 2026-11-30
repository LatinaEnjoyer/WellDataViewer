package app.project.welldataviewer.well;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "well")
public class Well {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String field;

    protected Well() {
        // Required by JPA
    }

    public Well(String name, String field) {
        this.name = name;
        this.field = field;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getField() { return field; }

    public void setName(String name) { this.name = name; }
    public void setField(String field) { this.field = field; }
}
