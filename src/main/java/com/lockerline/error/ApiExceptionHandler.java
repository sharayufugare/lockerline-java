package com.lockerline.error;

import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.List;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");

    private record FieldErrorItem(String field, String message) {}

    @ExceptionHandler(NoSuchTower.class)
    public ResponseEntity<ProblemDetail> handleNoSuchTower(NoSuchTower ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Tower not found");
        pd.setType(URI.create("/errors/no-such-tower"));
        pd.setTitle("Not Found");
        pd.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(NoSuchDoor.class)
    public ResponseEntity<ProblemDetail> handleNoSuchDoor(NoSuchDoor ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Door not found");
        pd.setType(URI.create("/errors/no-such-door"));
        pd.setTitle("Not Found");
        pd.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(NoSuchFlat.class)
    public ResponseEntity<ProblemDetail> handleNoSuchFlat(NoSuchFlat ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Flat not found");
        pd.setType(URI.create("/errors/no-such-flat"));
        pd.setTitle("Bad Request");
        pd.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(NoDoorFree.class)
    public ResponseEntity<ProblemDetail> handleNoDoorFree(NoDoorFree ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "No door free");
        pd.setType(URI.create("/errors/no-door-free"));
        pd.setTitle("Conflict");
        pd.setInstance(URI.create(request.getRequestURI()));

        var freeSizes = ex.getFreeSizes() != null
                ? ex.getFreeSizes().stream().map(Enum::name).toList()
                : List.of();
        pd.setProperty("freeSizes", freeSizes);

        return ResponseEntity.status(HttpStatus.CONFLICT).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(NoSuchParcel.class)
    public ResponseEntity<ProblemDetail> handleNoSuchParcel(NoSuchParcel ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Parcel not found");
        pd.setType(URI.create("/errors/no-such-parcel"));
        pd.setTitle("Not Found");
        pd.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation error");
        pd.setType(URI.create("/errors/validation"));
        pd.setTitle("Bad Request");
        pd.setInstance(URI.create(request.getRequestURI()));

        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new FieldErrorItem(
                        fe.getField(),
                        fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "invalid"
                ))
                .toList();

        pd.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request content");
        pd.setType(URI.create("/errors/validation"));
        pd.setTitle("Bad Request");
        pd.setInstance(URI.create(request.getRequestURI()));

        String field = "sizeClass";
        if (ex.getCause() instanceof JsonMappingException jme && !jme.getPath().isEmpty()) {
            String pathField = jme.getPath().get(0).getFieldName();
            if (pathField != null) {
                field = pathField;
            }
        } else if (ex.getMessage() != null && ex.getMessage().contains("flat")) {
            field = "flat";
        }

        var errors = List.of(new FieldErrorItem(field, "Invalid value"));
        pd.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid parameter: " + ex.getName());
        pd.setType(URI.create("/errors/validation"));
        pd.setTitle("Bad Request");
        pd.setInstance(URI.create(request.getRequestURI()));

        var errors = List.of(new FieldErrorItem(ex.getName(), "Type mismatch"));
        pd.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create("about:blank"));
        pd.setTitle("Not Found");
        pd.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(PROBLEM_JSON).body(pd);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
        pd.setType(URI.create("about:blank"));
        pd.setTitle("Internal Server Error");
        pd.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(PROBLEM_JSON).body(pd);
    }
}