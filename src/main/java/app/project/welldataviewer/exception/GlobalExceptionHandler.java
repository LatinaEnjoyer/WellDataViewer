package app.project.welldataviewer.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(409);
        pd.setTitle("Data Integrity Violation Exception");
        pd.setDetail("The provided data violates a database constraint.");
        return pd;
    }
}
