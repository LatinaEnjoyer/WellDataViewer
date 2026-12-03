package app.project.welldataviewer.well;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "well_header")
public class WellHeader {

    @Id
    @Column(name = "well_id")
    private Long wellId;

    @OneToOne(fetch = FetchType.LAZY,optional = false)
    @MapsId
    @JoinColumn(name ="well_id")
    private Well well;

    @Column(columnDefinition = "TEXT")
    private String comment;

    private String company;
    private String country;
    private String field;
    private String state;
    private String province;
    private String county;

    @Column(name = "api_number", length = 20)
    private String apiNumber;

    private String uwi;
    private String location;
    private String section;
    private String township;

    @Column(name = "range_value")
    private String range;

    @Column(name = "license_number")
    private String licenseNumber;

    @Column(name = "permanent_datum")
    private String permanentDatum;

    @Column(name = "spud_date")
    private LocalDate spudDate;

    @Column(name = "completion_date")
    private LocalDate completionDate;

    protected WellHeader() {
    }

    public WellHeader(Well well) {
        this.well = well;
    }

    public Long getWellId() {
        return wellId;
    }

    public Well getWell() {
        return well;
    }

    public String getComment() {
        return comment;
    }

    public String getCompany() {
        return company;
    }

    public String getCountry() {
        return country;
    }

    public String getState() {
        return state;
    }

    public String getProvince() {
        return province;
    }

    public String getCounty() {
        return county;
    }

    public String getApiNumber() {
        return apiNumber;
    }

    public String getUwi() {
        return uwi;
    }

    public String getLocation() {
        return location;
    }

    public String getSection() {
        return section;
    }

    public String getTownship() {
        return township;
    }

    public String getRange() {
        return range;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getPermanentDatum() {
        return permanentDatum;
    }

    public LocalDate getSpudDate() {
        return spudDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public void setApiNumber(String apiNumber) {
        this.apiNumber = apiNumber;
    }

    public void setUwi(String uwi) {
        this.uwi = uwi;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public void setTownship(String township) {
        this.township = township;
    }

    public void setRange(String range) {
        this.range = range;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public void setPermanentDatum(String permanentDatum) {
        this.permanentDatum = permanentDatum;
    }

    public void setSpudDate(LocalDate spudDate) {
        this.spudDate = spudDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }
}
