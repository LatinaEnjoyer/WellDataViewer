package app.project.welldataviewer.curve;

import app.project.welldataviewer.dataset.Dataset;
import jakarta.persistence.*;

@Entity
public class Curve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id", nullable = false)
    Dataset dataset;

    @Column(nullable = false)
    String mnemonic;

    String unit;

    String description;

    String curveValues;

    public Curve() {}
}
