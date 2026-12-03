package app.project.welldataviewer.dataset;

import app.project.welldataviewer.well.Well;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "dataset")
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "well_id",nullable = false)
    private Well well;

    private String name;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 10)
    private DatasetType type;
    @Column(name = "source_format",length = 10)
    private String format;
    @Column(name = "file_name")
    private String fileName;
    @Column(name = "depth_unit",length = 10)
    private String depthUnit;
    @Column(nullable = false)
    private double nullValue;
    @Column(name = "sample_count",nullable = false)
    private int sampleCount;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name ="depths",columnDefinition = "json",nullable = false)
    private List<Double> depths;
    @Column(name = "import_time")
    private LocalDateTime importTime;

    protected Dataset() {
    }

    public Dataset(Well well, String name, DatasetType type, String format, String fileName, String depthUnit, double nullValue, List<Double> depths) {
        this.well = well;
        this.name = name;
        this.type = type;
        this.format = format;
        this.fileName = fileName;
        this.depthUnit = depthUnit;
        this.nullValue = nullValue;
        this.sampleCount = depths.size();
        this.depths = depths;
        this.importTime = LocalDateTime.now();
    }


    public Long getId() {
        return id;
    }

    public Well getWell() {
        return well;
    }

    public String getName() {
        return name;
    }

    public DatasetType getType() {
        return type;
    }

    public String getFormat() {
        return format;
    }

    public String getFileName() {
        return fileName;
    }

    public String getDepthUnit() {
        return depthUnit;
    }

    public double getNullValue() {
        return nullValue;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public List<Double> getDepths() {
        return depths;
    }

    public LocalDateTime getImportTime() {
        return importTime;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(DatasetType type) {
        this.type = type;
    }

    public void setDepthUnit(String depthUnit) {
        this.depthUnit = depthUnit;
    }
}
