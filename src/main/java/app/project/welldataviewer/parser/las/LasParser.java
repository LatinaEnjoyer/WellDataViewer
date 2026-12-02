package app.project.welldataviewer.parser.las;

import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.LogFileParser;
import app.project.welldataviewer.parser.ParsedLog;
import org.springframework.stereotype.Component;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
    @Component
public class LasParser implements LogFileParser {

    private final LasSectionParser sectionParser = new LasSectionParser();
    private final LasHeaderLineParser headerParser = new LasHeaderLineParser();
    private final LasDataParser dataParser= new LasDataParser();

    @Override
    public boolean supports(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".las");
    }
    @Override
    public ParsedLog parse(Reader reader){
       LasSections sections = sectionParser.parse(reader);

        List<HeaderItem> version = parseHeaders(sections.version());
        // checks version and data section before anything else is parsed
        checkVersion(version);
        if (!sections.hasDataSection()) {
            throw new LasParseException("missing ~A section", 0);
        }

        List<HeaderItem> well = parseHeaders(sections.well());
        List<HeaderItem> curves = parseHeaders(sections.curves());
        List<HeaderItem> parameters = parseHeaders(sections.parameters());

        double nullValue = findNullValue(well);
        double[][] values = dataParser.parse(sections.data(),curves.size(),nullValue);

        return new ParsedLog(version,well,curves,parameters,sections.other(),values);
    }

    private List<HeaderItem> parseHeaders(List<NumberedLine> lines){
        List<HeaderItem> parsedSection = new ArrayList<>();
        for(NumberedLine line : lines){
            HeaderItem item = headerParser.parse(line.text(),line.lineNumber());
            parsedSection.add(item);
        }
        return parsedSection;
    }

    private double findNullValue(List<HeaderItem> well){
        for(HeaderItem item : well){
            if(item.mnemonic().equalsIgnoreCase("NULL")){
                try{ return Double.parseDouble(item.value());}catch(NumberFormatException e){
                    throw new LasParseException("invalid NULL value in ~W section: "+item.value(),0);
                }
            }
        }
        throw new LasParseException("missing NULL in ~W section", 0);
    }

    private void checkVersion(List<HeaderItem> version) {
        for (HeaderItem item : version) {
            if (item.mnemonic().equalsIgnoreCase("VERS")) {
                String value = item.value();
                if (value.startsWith("2")) return;           // supported
                throw new LasParseException("LAS version " + value + " is not supported, only 2.0", 0);
            }
        }
        throw new LasParseException("missing VERS in ~V section", 0);
    }
}
