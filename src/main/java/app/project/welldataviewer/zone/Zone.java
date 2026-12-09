package app.project.welldataviewer.zone;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Zone {

    // Used when a zone has no color of its own
    public static final String DEFAULT_COLOR = "#A0A0A0";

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

    // Hex color such as #FF8800. Null means the zone uses DEFAULT_COLOR.
    @Column(length = 7)
    private String color;

    // empty constructor for JPA
    protected Zone() {}

    public Zone(String name, double topDepth, double bottomDepth, Long wellId) {
        this(name, topDepth, bottomDepth, wellId, null);
    }

    public Zone(String name, double topDepth, double bottomDepth, Long wellId, String color) {
        this.name = name;
        this.topDepth = topDepth;
        this.bottomDepth = bottomDepth;
        this.wellId = wellId;
        this.color = (color == null || color.isBlank()) ? null : color.trim();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getTopDepth() { return topDepth; }
    public double getBottomDepth() { return bottomDepth; }
    public Long getWellId() { return wellId; }
    public String getColor() { return color != null ? color : DEFAULT_COLOR; }
}