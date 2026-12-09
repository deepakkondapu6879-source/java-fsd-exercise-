package com.example.employeemanagement.exception;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ResourceNotFoundException.class)
 public ResponseEntity<Map<String,Object>> notFound(ResourceNotFoundException e){return body(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException e){
  String msg=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).collect(Collectors.joining(", "));
  return body(HttpStatus.BAD_REQUEST,msg);
 }
 @ExceptionHandler(DuplicateEmployeeException.class)
 public ResponseEntity<Map<String,Object>> duplicateEmployee(DuplicateEmployeeException e){return body(HttpStatus.CONFLICT,e.getMessage());}
 @ExceptionHandler(DuplicateKeyException.class)
 public ResponseEntity<Map<String,Object>> duplicate(DuplicateKeyException e){return body(HttpStatus.CONFLICT,"An employee with this email already exists");}
 private ResponseEntity<Map<String,Object>> body(HttpStatus s,String msg){
  Map<String,Object> m=new LinkedHashMap<>(); m.put("timestamp",Instant.now().toString()); m.put("status",s.value()); m.put("error",s.getReasonPhrase()); m.put("message",msg);
  return ResponseEntity.status(s).body(m);
 }
}
