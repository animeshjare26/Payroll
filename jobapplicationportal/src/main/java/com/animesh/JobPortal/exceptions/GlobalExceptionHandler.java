package com.animesh.JobPortal.exceptions;


import com.animesh.JobPortal.utils.GenericResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler({DataNotFoundException.class, ResourceAlreadyExist.class})
    public ResponseEntity<GenericResponse<Object>> handleDataNotFoundException(RuntimeException exception) {
        return ResponseEntity.ok(GenericResponse.error(null, exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponse<Object>> handleAllException(Exception exception) {
        return ResponseEntity.ok(GenericResponse.error(null, exception.getMessage()));
    }

    @ExceptionHandler(EmailSendingException.class)
    public ResponseEntity<GenericResponse<Object>> handleEmailSendingException(EmailSendingException exception) {
        return new ResponseEntity<>(GenericResponse.error(null, exception.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<GenericResponse<Object>> handleValidationExceptions(org.springframework.web.bind.MethodArgumentNotValidException ex) {
        java.util.Map<String, String> errors = new java.util.HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((org.springframework.validation.FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(GenericResponse.error(errors, "Validation failed"));
    }
}
