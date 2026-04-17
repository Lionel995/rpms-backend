package ResourcePortofolioManager.rpms.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ─── VALIDATION ERRORS (@Valid failures) ─────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        ErrorResponse response = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed. Please check your inputs.",
                request.getRequestURI(),
                LocalDateTime.now(),
                fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // ─── WRONG EMAIL OR PASSWORD ──────────────────────────────
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            HttpServletRequest request) {
        return buildError(HttpStatus.UNAUTHORIZED,
                "Invalid email or password.", request);
    }

    // ─── ACCESS DENIED (wrong role) ───────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            HttpServletRequest request) {
        return buildError(HttpStatus.FORBIDDEN,
                "You don't have permission to access this resource.", request);
    }

    // ─── AUTHENTICATION ERRORS (no token etc) ────────────────
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthException(
            HttpServletRequest request) {
        return buildError(HttpStatus.UNAUTHORIZED,
                "Authentication required. Please login.", request);
    }

    // ─── JWT TOKEN EXPIRED ────────────────────────────────────
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwt(
            HttpServletRequest request) {
        return buildError(HttpStatus.UNAUTHORIZED,
                "Session expired. Please login again.", request);
    }

    // ─── JWT MALFORMED ────────────────────────────────────────
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJwt(
            HttpServletRequest request) {
        return buildError(HttpStatus.UNAUTHORIZED,
                "Invalid authentication token.", request);
    }

    // ─── ALL RUNTIME EXCEPTIONS (our custom ones) ─────────────
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ─── ANYTHING ELSE ────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex, HttpServletRequest request) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong. Please try again later.", request);
    }

    // ─── HELPER ───────────────────────────────────────────────
    private ResponseEntity<ErrorResponse> buildError(
            HttpStatus status, String message, HttpServletRequest request) {
        ErrorResponse response = new ErrorResponse(
                status.value(),
                message,
                request.getRequestURI(),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(status).body(response);
    }
}