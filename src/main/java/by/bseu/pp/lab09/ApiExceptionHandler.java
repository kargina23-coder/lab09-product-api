package by.bseu.pp.lab09;

import java.util.*;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

 @ExceptionHandler(NotFoundException.class)
 public ResponseEntity<ApiError> notFound(NotFoundException ex) {
  ApiError error = new ApiError(404, "NOT_FOUND", ex.getMessage(), Map.of());
  return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
 }

 @ExceptionHandler(ConflictException.class)
 public ResponseEntity<ApiError> conflict(ConflictException ex) {
  ApiError error = new ApiError(409, "CONFLICT", ex.getMessage(), Map.of());
  return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
 }

 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex) {
  Map<String, String> fieldErrors = new LinkedHashMap<>();
  for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
   String message = fieldError.getDefaultMessage() != null
           ? fieldError.getDefaultMessage()
           : "Некорректное значение";
   fieldErrors.putIfAbsent(fieldError.getField(), message);
  }
  ApiError error = new ApiError(400, "VALIDATION_ERROR", "Ошибка проверки входных данных", fieldErrors);
  return ResponseEntity.badRequest().body(error);
 }

 @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
 public ResponseEntity<ApiError> badRequest(Exception ex) {
  return ResponseEntity.badRequest().body(new ApiError(400, "BAD_REQUEST", "Некорректный JSON или тип параметра", Map.of()));
 }
}
