package app.project.welldataviewer.parser.las;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class LargeLasFile {

    private LargeLasFile() {
    }

    static Path write(Path folder, int rows, int curves) throws IOException {
        Path file = folder.resolve("perf-" + rows + "x" + curves + ".las");
        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            out.write("~VERSION INFORMATION\n");
            out.write(" VERS .   2.0     : CWLS LAS VERSION 2.0\n");
            out.write(" WRAP .   NO      : One line per depth step\n");
            out.write("~WELL INFORMATION\n");
            out.write(" STRT .M  1000    : START DEPTH\n");
            out.write(" STOP .M  " + depth(rows - 1) + " : STOP DEPTH\n");
            out.write(" STEP .M  0.1     : STEP\n");
            out.write(" NULL .   -999.25 : NULL VALUE\n");
            out.write(" WELL .   PERF    : WELL\n");
            out.write("~CURVE INFORMATION\n");
            out.write(" DEPT .M          : Depth\n");
            for (int c = 1; c <= curves; c++) {
                out.write(" C" + c + "   .API        : Curve " + c + "\n");
            }
            out.write("~ASCII LOG DATA\n");

            StringBuilder line = new StringBuilder();
            for (int row = 0; row < rows; row++) {
                line.setLength(0);
                line.append(depth(row));
                for (int c = 1; c <= curves; c++) {
                    // every 1000th row is a null value, like real logs with gaps
                    double value = row % 1000 == 0 ? -999.25 : Math.round(50 + 40 * Math.sin(row * 0.01 + c) * 1000) / 1000.0;
                    line.append(' ').append(value);
                }
                out.write(line.append('\n').toString());
            }
        }
        return file;
    }

    private static double depth(int row) {
        return Math.round((1000 + row * 0.1) * 10) / 10.0;
    }
}
