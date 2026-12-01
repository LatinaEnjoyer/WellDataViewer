package app.project.welldataviewer.parser.las;

import java.util.ArrayList;
import java.util.List;

class LasDataParser {

    public double[][] parse(List<NumberedLine> lines, int curveCount, double nullValue) {
        List<Double> values = new ArrayList<>();
        int lastLine = 0;

        for(NumberedLine line : lines){
            lastLine = line.lineNumber();
            //trimming lines to get values
            String[] tokens = line.text().strip().split("\\s+");
            for(String token : tokens){
                try {
                    double value = Double.parseDouble(token);
                    //converting nullvalue to NaN
                    if (Math.abs(value - nullValue) < 1e-9) {
                        value = Double.NaN;
                    }
                    values.add(value);
                }catch(NumberFormatException e){
                    throw new LasParseException("not a number: "+ token, line.lineNumber());
                }
            }
        }
        if(values.size() % curveCount != 0) throw new LasParseException("curve count mismatch",lastLine);
        //counting matching rows of curves
        int rows = values.size()/curveCount;
        double[][] result = new double[curveCount][rows];
        //filling result
        for (int i = 0; i < values.size(); i++) {
            result[i % curveCount][i / curveCount] = values.get(i);
        }
        return result;
    }
}
