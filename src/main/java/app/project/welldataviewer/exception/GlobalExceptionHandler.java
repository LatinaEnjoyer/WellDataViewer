package app.project.welldataviewer.exception;

import app.project.welldataviewer.parser.LogParseException;
import app.project.welldataviewer.parser.csv.CsvParseException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(409);
        pd.setTitle("Data Integrity Violation Exception");
        pd.setDetail("The provided data violates a database constraint.");
        return pd;

    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleResourceNotFoundException(ResourceNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(404);
        pd.setTitle("Resource Not Found");
        pd.setDetail(ex.getMessage());
        return pd;

    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations()
                .forEach(violation -> errors.put(violation.getPropertyPath().toString(), violation.getMessage()));

        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Validation Failed");
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(CsvParseException.class)
    ProblemDetail handleCsvParseException(CsvParseException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Invalid CSV File");
        pd.setDetail(ex.getMessage());
        pd.setProperty("line", ex.getLineNumber());
        return pd;


    }
    @ExceptionHandler(LogParseException.class)
    ProblemDetail handleLogParseException(LogParseException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Invalid Log File");
        pd.setDetail(ex.getMessage());
        if (ex.getLineNumber() > 0) {
            pd.setProperty("line", ex.getLineNumber());
        }
        return pd;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Invalid Request");
        pd.setDetail(ex.getMessage());
        return pd;
    }
}
