package com.college.stock.exception;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDateTime; import java.util.Map;
@RestControllerAdvice
@SuppressWarnings("null")
public class GlobalExceptionHandler {
 @ExceptionHandler(NotFoundException.class) public ResponseEntity<?> notFound(RuntimeException e){return response(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler({InvalidRequestStateException.class,InsufficientStockException.class,IllegalArgumentException.class}) public ResponseEntity<?> invalid(RuntimeException e){return response(HttpStatus.BAD_REQUEST,e.getMessage());}
 @ExceptionHandler(AccessDeniedException.class) public ResponseEntity<?> denied(RuntimeException e){return response(HttpStatus.FORBIDDEN,e.getMessage());}
 @ExceptionHandler(Exception.class) public ResponseEntity<?> internal(Exception e){return response(HttpStatus.INTERNAL_SERVER_ERROR,"Request failed. Check application logs.");}
 private ResponseEntity<Map<String,Object>> response(HttpStatus status,String message){return ResponseEntity.status(status).body(Map.of("timestamp",LocalDateTime.now(),"status",status.value(),"error",message==null?"Request failed":message));}
}
