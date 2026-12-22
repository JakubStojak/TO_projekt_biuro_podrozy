package pl.edu.agh.to.travelagency.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.edu.agh.to.travelagency.dto.ErrorResponse;

import java.util.NoSuchElementException;

// zamienia wyjątki z nowych kontrolerów na błędy HTTP
@RestControllerAdvice(assignableTypes = {ManagementController.class, ContractController.class, ServiceOptionController.class,
        AccountingController.class, ProviderController.class})
public class ApiExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> notFound(NoSuchElementException e) {
        return build(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler({IllegalArgumentException.class, NullPointerException.class})
    public ResponseEntity<ErrorResponse> badRequest(RuntimeException e) {
        return build(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> conflict(IllegalStateException e) {
        return build(HttpStatus.CONFLICT, e);
    }

    private static ResponseEntity<ErrorResponse> build(HttpStatus status, Exception e) {
        String message = e.getMessage() != null ? e.getMessage() : "Niepoprawne dane";
        return ResponseEntity.status(status).body(new ErrorResponse(message));
    }
}
