package app.project.welldataviewer.surveypoint;

import app.project.welldataviewer.dataset.Dataset;
import jakarta.persistence.*;

@Entity
@Table(name = "survey_point")
public class SurveyPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "dataset_id",nullable = false)
    private Dataset dataset;
    @Column(nullable = false)
    private Double md;
    private Double inclination;
    private Double azimuth;
    private Double tvd;
    private Double easting;
    private Double northing;


    protected SurveyPoint() {
    }

    public SurveyPoint(Dataset dataset, Double md, Double inclination, Double azimuth, Double tvd, Double easting, Double northing) {
        this.dataset = dataset;
        this.md = md;
        this.inclination = inclination;
        this.azimuth = azimuth;
        this.tvd = tvd;
        this.easting = easting;
        this.northing = northing;
    }

    public Long getId() {
        return id;
    }

    public Dataset getDataset() {
        return dataset;
    }

    public Double getMd() {
        return md;
    }

    public Double getInclination() {
        return inclination;
    }

    public Double getAzimuth() {
        return azimuth;
    }

    public Double getTvd() {
        return tvd;
    }

    public Double getEasting() {
        return easting;
    }

    public Double getNorthing() {
        return northing;
    }
}
