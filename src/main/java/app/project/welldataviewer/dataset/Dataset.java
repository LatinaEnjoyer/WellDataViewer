package app.project.welldataviewer.dataset;

import app.project.welldataviewer.well.Well;
import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "well_id", nullable = false)
    Well well;

    String name;

    String type;

    String sourceFormat;

    String fileName;

    String depthUnit;

    Double nullValue;

    @Column(nullable = false)
    int sampleCount;

    @Column(nullable = false)
    String depths;

    LocalDate importedAt;

    public Dataset() {}
}
