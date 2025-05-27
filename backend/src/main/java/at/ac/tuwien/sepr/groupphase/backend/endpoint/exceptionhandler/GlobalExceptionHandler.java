package at.ac.tuwien.sepr.groupphase.backend.endpoint.exceptionhandler;

import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.ValidationException;
import net.minidev.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Register all your Java exceptions here to map them into meaningful HTTP exceptions.
 * If you have special cases which are only important for specific endpoints, use ResponseStatusExceptions
 * https://www.baeldung.com/exception-handling-for-rest-with-spring#responsestatusexception
 */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private JSONObject createBodyForError(String error, String details) {
        LOGGER.trace("createBodyForError: error: {}, details: {}", error, details);

        JSONObject body = new JSONObject();
        body.put("error", error);
        body.put("details", details);
        return body;
    }

    private JSONObject createBodyForErrors(String error, Map<String, String> details) {
        LOGGER.trace("createBodyForErrors: error: {}, details: {}", error, details);

        JSONObject body = new JSONObject();
        body.put("error", error);
        body.put("details", details);
        return body;
    }

    @ExceptionHandler(value = {NotFoundException.class})
    protected ResponseEntity<Object> handleNotFound(RuntimeException ex, WebRequest request) {
        LOGGER.warn(ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Not found", ex.getMessage()), new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        LOGGER.warn("Validation failed: {}", ex.getMessage());
        Map<String, String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(FieldError::getField, field -> String.valueOf(field.getDefaultMessage()), (a, b) -> a));

        return handleExceptionInternal(ex, createBodyForErrors("Validation failed", errors), headers, HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @ExceptionHandler(value = {ConflictException.class})
    protected ResponseEntity<Object> handleConflict(ConflictException ex, WebRequest request) {
        LOGGER.warn("Conflict: {}", ex.getConflicts());
        return handleExceptionInternal(ex, createBodyForErrors("Conflict error", ex.getConflicts()), new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(value = {BadCredentialsException.class})
    protected ResponseEntity<Object> handleAuthenticationException(BadCredentialsException ex, WebRequest request) {
        LOGGER.warn("Authentication failed: {}", ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Login failed", "Bad credentials"), new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(value = {AccessDeniedException.class})
    protected ResponseEntity<Object> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        LOGGER.warn("Access denied: {}", ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Forbidden access", "Access denied"), new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(value = {ValidationException.class})
    protected ResponseEntity<Object> handleValidationException(ValidationException ex, WebRequest request) {
        HttpHeaders headers = new HttpHeaders();
        return handleExceptionInternal(ex, createBodyForError("Validation failed", ex.getMessage()), headers, HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @ExceptionHandler(value = {Exception.class})
    protected ResponseEntity<Object> handleGenericException(Exception ex, WebRequest request) {
        LOGGER.error("An unexpected error occurred: {} {}", ex, ex.getMessage());
        return handleExceptionInternal(ex, createBodyForError("Internal Server Error", "An unexpected error occurred on the server."), new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
}
