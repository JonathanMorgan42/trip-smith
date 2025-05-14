package at.ac.tuwien.sepr.groupphase.backend.endpoint.exceptionhandler;

import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.LinkedHashMap;
import java.util.List;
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

    /**
     * Use the @ExceptionHandler annotation to write handler for custom exceptions.
     */
    @ExceptionHandler(value = {NotFoundException.class})
    protected ResponseEntity<Object> handleNotFound(RuntimeException ex, WebRequest request) {
        LOGGER.warn(ex.getMessage());
        return handleExceptionInternal(ex, ex.getMessage(), new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    /**
     * Override methods from ResponseEntityExceptionHandler to send a customized HTTP response for a know exception
     * from e.g. Spring
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        //Get all errors
        Map<String, List<String>> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.groupingBy(FieldError::getField, Collectors.mapping(
                FieldError::getDefaultMessage,
                Collectors.toList()
            )));
        body.put("Validation errors", errors);

        ObjectMapper mapper = new ObjectMapper();
        String jsonBody = null;
        try {
            jsonBody = mapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        return new ResponseEntity<>(jsonBody, headers, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    /**
     * Handles ConflictException by creating a response entity with a detailed conflict map
     * and returning an HTTP 409 (Conflict) status.
     *
     * @param ex      The ConflictException that was thrown, containing details about the conflicts.
     * @param request The current web request being processed.
     * @return A ResponseEntity containing the conflict details in the response body and an HTTP 409 status.
     */
    @ExceptionHandler(value = {ConflictException.class})
    protected ResponseEntity<Object> handleConflict(ConflictException ex, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>(ex.getConflicts());
        return handleExceptionInternal(ex, body, new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    /**
     * Handles authentication-related exceptions of type BadCredentialsException.
     * This method is triggered when a BadCredentialsException is thrown and
     * sends a detailed HTTP 401 (Unauthorized) response.
     *
     * @param ex      The BadCredentialsException instance that was thrown, containing
     *                detailed information about the authentication failure.
     * @param request The current web request being processed.
     * @return A ResponseEntity containing an error message in the response body and an HTTP 401 (Unauthorized) status.
     */
    @ExceptionHandler(value = {BadCredentialsException.class})
    protected ResponseEntity<Object> handleAuthenticationException(BadCredentialsException ex, WebRequest request) {
        LOGGER.warn("Authentication failed: {}", ex.getMessage());
        return handleExceptionInternal(ex, ex.getMessage(), new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
    }

    /**
     * Handles exceptions related to denied access attempts.
     * This method is triggered when a AccessDeniedException is thrown and
     * sends a detailed HTTP 403 (Forbidden) response.
     *
     * @param ex      The AccessDeniedException instance that was thrown, containing
     *                information about the failed access attempt.
     * @param request The current web request being processed.
     * @return A ResponseEntity containing an error message in the response body and an HTTP 403 (Forbidden) status.
     */
    @ExceptionHandler(value = {AccessDeniedException.class})
    protected ResponseEntity<Object> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        LOGGER.warn("Access denied: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", ex.getMessage());
        return handleExceptionInternal(ex, body, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    /**
     * Handles ValidationExceptions by creating a response entity with a list of validation failures
     * and returning an HTTP 422 Unprocessable Entity status.
     *
     * @param ex      The ValidationException that was thrown, containing details about the validation failures.
     * @param request The current web request being processed.
     * @return A ResponseEntity containing the validation failures in the response body and an HTTP 422 status.
     */
    @ExceptionHandler(value = {ValidationException.class})
    protected ResponseEntity<Object> handleValidationException(ValidationException ex, WebRequest request) {
        LOGGER.warn("Validation failed: {}", ex.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", ex.getMessage());
        body.put("details", ex.getValidationFailures());
        return handleExceptionInternal(ex, body, new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @ExceptionHandler(value = {jakarta.validation.ValidationException.class})
    protected ResponseEntity<Object> handleValidationException(jakarta.validation.ValidationException ex, WebRequest request) {
        return handleExceptionInternal(ex, ex.getMessage(), new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY, request);
    }
}
