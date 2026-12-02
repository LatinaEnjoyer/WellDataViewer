package app.project.welldataviewer.well;

import jakarta.persistence.*;

@Entity
@Table(name = "well_attribute")
public class WellAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "well_id", nullable = false)
    private Well well;

    @Column(name = "dataset_id")
    private Long datasetId;
    @Column(nullable = false, length = 50)
    private String mnemonic;
    @Column(length = 30)
    private String unit;

    private String value;
    private String description;

    protected WellAttribute() {
    }

    public WellAttribute(Well well, Long datasetId, String mnemonic, String unit, String value, String description) {
        this.well = well;
        this.datasetId = datasetId;
        this.mnemonic = mnemonic;
        this.unit = unit;
        this.value = value;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public Well getWell() {
        return well;
    }

    public Long getDatasetId() {
        return datasetId;
    }

    public String getMnemonic() {
        return mnemonic;
    }

    public String getUnit() {
        return unit;
    }

    public String getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public void setMnemonic(String mnemonic) {
        this.mnemonic = mnemonic;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
