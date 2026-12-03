package app.project.welldataviewer.curve;

import app.project.welldataviewer.dataset.Dataset;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "curve")
public class Curve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id", nullable = false)
    private Dataset dataset;
    @Column(length = 50,nullable = false)
    private String mnemonic;
    @Column(length = 30)
    private String unit;
    private String description;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "curve_values",columnDefinition = "json",nullable = false)
    private List<Double> curveValues;

    protected Curve() {
    }

    public Curve(Dataset dataset, String mnemonic, String unit, String description, List<Double> curveValues) {
        if (curveValues.size() != dataset.getSampleCount()) {
            throw new IllegalArgumentException(
                    "curve " + mnemonic + " has " + curveValues.size()
                            + " values, expected " + dataset.getSampleCount());
        }
        this.dataset = dataset;
        this.mnemonic = mnemonic;
        this.unit = unit;
        this.description = description;
        this.curveValues = curveValues;
    }

    public Long getId() {
        return id;
    }

    public Dataset getDataset() {
        return dataset;
    }

    public String getMnemonic() {
        return mnemonic;
    }

    public String getUnit() {
        return unit;
    }

    public String getDescription() {
        return description;
    }

    public List<Double> getCurveValues() {
        return curveValues;
    }

    public void setMnemonic(String mnemonic) {
        this.mnemonic = mnemonic;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
