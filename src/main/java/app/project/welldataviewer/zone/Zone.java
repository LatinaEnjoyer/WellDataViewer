package app.project.welldataviewer.zone;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double topDepth;

    @Column(nullable = false)
    private double bottomDepth;

    // References the well by id instead of a JPA relation, keeping the zone package loosely coupled to the well package
    @Column(name = "well_id", nullable = false)
    private Long wellId;

    // empty constructor for JPA
    protected Zone() {}

    public Zone(String name, double topDepth, double bottomDepth, Long wellId) {
        this.name = name;
        this.topDepth = topDepth;
        this.bottomDepth = bottomDepth;
        this.wellId = wellId;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getTopDepth() { return topDepth; }
    public double getBottomDepth() { return bottomDepth; }
    public Long getWellId() { return wellId; }
}