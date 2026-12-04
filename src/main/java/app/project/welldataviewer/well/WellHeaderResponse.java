package app.project.welldataviewer.well;


import java.time.LocalDate;

public record WellHeaderResponse(Well well, String comment,
                                 String company,
                                 String country,
                                 String field,
                                 String state,
                                 String province,
                                 String county,
                                 String apiNumber,
                                 String uwi,
                                 String location,
                                 String section,
                                 String township,
                                 String range,
                                 String licenseNumber,
                                 String permanentDatum,
                                 LocalDate spudDate,
                                 LocalDate completionDate) {
}
