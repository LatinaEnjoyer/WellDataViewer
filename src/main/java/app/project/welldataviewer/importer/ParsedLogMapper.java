package app.project.welldataviewer.importer;

import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetType;
import app.project.welldataviewer.surveypoint.SurveyPoint;
import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.LogParseException;
import app.project.welldataviewer.parser.ParsedLog;
import app.project.welldataviewer.well.Well;
import app.project.welldataviewer.well.WellAttribute;
import app.project.welldataviewer.well.WellHeader;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

@Component
public class ParsedLogMapper {

    private static final int DEPTH_COLUMN = 0;

    // ~W items that describe the file itself (depth range, step, null marker), not the well.
    // WELL is NOT here: the file's well name is kept as an attribute.
    private static final Set<String> DATASET_MNEMONICS = Set.of("STRT", "STOP", "STEP", "NULL");

    // [2] getter + setter, so we can check if a field is already filled
    private record HeaderField(Function<WellHeader, String> getter,
                               BiConsumer<WellHeader, String> setter) {}

    // ~W mnemonic -> WellHeader field (LAS 2.0 standard )
    private static final Map<String, HeaderField> HEADER_FIELDS = Map.ofEntries(
            Map.entry("COMP", new HeaderField(WellHeader::getCompany, WellHeader::setCompany)),
            Map.entry("FLD",  new HeaderField(WellHeader::getField, WellHeader::setField)),       // [3]
            Map.entry("CTRY", new HeaderField(WellHeader::getCountry, WellHeader::setCountry)),
            Map.entry("STAT", new HeaderField(WellHeader::getState, WellHeader::setState)),
            Map.entry("PROV", new HeaderField(WellHeader::getProvince, WellHeader::setProvince)),
            Map.entry("CNTY", new HeaderField(WellHeader::getCounty, WellHeader::setCounty)),
            Map.entry("API",  new HeaderField(WellHeader::getApiNumber, WellHeader::setApiNumber)),
            Map.entry("UWI",  new HeaderField(WellHeader::getUwi, WellHeader::setUwi)),
            Map.entry("LOC",  new HeaderField(WellHeader::getLocation, WellHeader::setLocation)),
            Map.entry("SECT", new HeaderField(WellHeader::getSection, WellHeader::setSection)),
            Map.entry("TOWN", new HeaderField(WellHeader::getTownship, WellHeader::setTownship)),
            Map.entry("RANG", new HeaderField(WellHeader::getRange, WellHeader::setRange)),
            Map.entry("LIC",  new HeaderField(WellHeader::getLicenseNumber, WellHeader::setLicenseNumber)),
            Map.entry("PDAT", new HeaderField(WellHeader::getPermanentDatum, WellHeader::setPermanentDatum))
    );

    // survey column to accepted curve mnemonics
    private static final List<String> MD_NAMES   = List.of("MD", "DEPT", "DEPTH");
    private static final List<String> INC_NAMES  = List.of("INC", "INCL", "DEVI");
    private static final List<String> AZI_NAMES  = List.of("AZI", "AZIM", "HAZI");
    private static final List<String> TVD_NAMES  = List.of("TVD");
    private static final List<String> EAST_NAMES = List.of("EAST", "E", "EW", "X");
    private static final List<String> NRTH_NAMES = List.of("NORTH", "N", "NS", "Y");

    public List<String> checkWellName(ParsedLog log, Well well) {
        String nameInFile = findValue(log.well(), "WELL");
        if (nameInFile != null && !nameInFile.isBlank()
                && !nameInFile.strip().equalsIgnoreCase(well.getName().strip())) {
            return List.of("File says well '" + nameInFile.strip()
                    + "', but it was uploaded to '" + well.getName() + "'");
        }
        return List.of();
    }

    public Dataset toDataset(ParsedLog log, Well well, DatasetType type, String fileName) {
        if (log.curves().isEmpty()) {
            throw new LogParseException("file has no curves in ~C section");
        }
        HeaderItem depthCurve = log.curves().get(DEPTH_COLUMN);
        List<Double> depths = toList(log.values()[DEPTH_COLUMN]);

        return new Dataset(
                well,
                stripExtension(fileName),
                type,
                formatOf(fileName),
                fileName,
                depthCurve.unit(),
                parseNullValue(log),
                depths);
    }

    public List<SurveyPoint> toSurveyPoints(ParsedLog log, Dataset dataset) {
        double[][] v = log.values();
        int md   = requireColumn(log, MD_NAMES, "MD");
        int inc  = requireColumn(log, INC_NAMES, "inclination");   // [1]
        int azi  = requireColumn(log, AZI_NAMES, "azimuth");       // [1]
        int tvd  = findColumn(log, TVD_NAMES);
        int east = findColumn(log, EAST_NAMES);
        int nrth = findColumn(log, NRTH_NAMES);

        List<SurveyPoint> points = new ArrayList<>();
        for (int row = 0; row < dataset.getSampleCount(); row++) {
            Double mdValue = valueAt(v, md, row);
            if (mdValue == null) continue;           // md is NOT NULL in DB skip rows without it
            points.add(new SurveyPoint(dataset, mdValue,
                    valueAt(v, inc, row), valueAt(v, azi, row), valueAt(v, tvd, row),
                    valueAt(v, east, row), valueAt(v, nrth, row)));
        }
        return points;
    }

    public List<Curve> toCurves(ParsedLog log, Dataset dataset) {
        List<Curve> curves = new ArrayList<>();
        // skips the index curve it is already stored as Dataset.depths
        for (int i = DEPTH_COLUMN + 1; i < log.curves().size(); i++) {
            HeaderItem item = log.curves().get(i);
            curves.add(new Curve(dataset, item.mnemonic(), item.unit(),
                    item.description(), toList(log.values()[i])));
        }
        return curves;
    }

    public List<WellAttribute> toWellAttributes(List<HeaderItem> unmapped, Well well, Long datasetId) {
        return unmapped.stream()
                .map(item -> new WellAttribute(well, datasetId, item.mnemonic(),
                        item.unit(), item.value(), item.description()))
                .toList();
    }

    /**
     * Fills only EMPTY WellHeader fields, so values the user has edited are never overwritten.
     * Returns every item it did not use, so nothing from the file is lost.
     */
    public List<HeaderItem> applyHeader(ParsedLog log, WellHeader header) {
        List<HeaderItem> unmapped = new ArrayList<>();

        for (HeaderItem item : log.well()) {
            String key = item.mnemonic().toUpperCase();
            if (DATASET_MNEMONICS.contains(key)) continue;

            HeaderField field = HEADER_FIELDS.get(key);
            if (field != null) {
                // [2] only fill when the header field is still empty
                if (hasValue(item) && isBlank(field.getter().apply(header))) {
                    field.setter().accept(header, item.value().strip());
                }
            } else if (key.equals("SPUD")) {
                LocalDate date = parseDate(item.value());
                if (date == null) {
                    unmapped.add(item);
                } else if (header.getSpudDate() == null) {
                    header.setSpudDate(date);
                }
            } else if (hasValue(item)) {
                unmapped.add(item);
            }
        }

        // ~P parameters are per-run values keeps them as dataset-linked attributes
        log.parameters().stream().filter(this::hasValue).forEach(unmapped::add);

        // the comment follows the same rule don't replace what is already there
        if (log.other() != null && !log.other().isBlank() && isBlank(header.getComment())) {
            header.setComment(log.other().strip());
        }
        return unmapped;
    }

    private String findValue(List<HeaderItem> items, String mnemonic) {
        for (HeaderItem item : items) {
            if (item.mnemonic().equalsIgnoreCase(mnemonic)) return item.value();
        }
        return null;
    }

    private double parseNullValue(ParsedLog log) {
        // LasParser already validated NULL default kept for other formats CSV
        String raw = findValue(log.well(), "NULL");
        return raw == null ? -999.25 : Double.parseDouble(raw.strip());
    }

    // NaN = LAS null to null, so the JSON holds a valid JSON null
    private List<Double> toList(double[] column) {
        List<Double> list = new ArrayList<>(column.length);
        for (double d : column) list.add(Double.isNaN(d) ? null : d);
        return list;
    }

    private int findColumn(ParsedLog log, List<String> names) {
        for (int i = 0; i < log.curves().size(); i++) {
            if (names.contains(log.curves().get(i).mnemonic().toUpperCase())) return i;
        }
        return -1;
    }

    private int requireColumn(ParsedLog log, List<String> names, String label) {
        int idx = findColumn(log, names);
        if (idx < 0) {
            //show what the file has, so the user sees if they picked the wrong type
            throw new LogParseException("SURVEY needs a " + label + " curve " + names
                    + ". Found: " + log.curves().stream().map(HeaderItem::mnemonic).toList());
        }
        return idx;
    }

    private Double valueAt(double[][] values, int column, int row) {
        if (column < 0) return null;
        double d = values[column][row];
        return Double.isNaN(d) ? null : d;
    }

    private boolean hasValue(HeaderItem item) {
        return item.value() != null && !item.value().isBlank();
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) return null;
        for (String pattern : List.of("yyyy-MM-dd", "dd-MMM-yyyy", "dd.MM.yyyy", "dd/MM/yyyy")) {
            try {
                return LocalDate.parse(raw.strip(), DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)); // [6]
            } catch (DateTimeParseException ignored) { }
        }
        return null;
    }

    private String stripExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    private String formatOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(dot + 1).toUpperCase() : "UNKNOWN";
    }
}