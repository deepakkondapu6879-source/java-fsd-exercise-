package com.example.approvalflow.exception;
import com.example.approvalflow.common.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.time.Instant; import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private ResponseEntity<ApiErrorResponse> error(HttpStatus status,String message,HttpServletRequest req,Map<String,String> fields){return ResponseEntity.status(status).body(new ApiErrorResponse(false,message,status.value(),req.getRequestURI(),Instant.now(),fields));}
 @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ApiErrorResponse> notFound(ResourceNotFoundException ex,HttpServletRequest req){return error(HttpStatus.NOT_FOUND,ex.getMessage(),req,Map.of());}
 @ExceptionHandler(BadRequestException.class) public ResponseEntity<ApiErrorResponse> badRequest(BadRequestException ex,HttpServletRequest req){return error(HttpStatus.BAD_REQUEST,ex.getMessage(),req,Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException ex,HttpServletRequest req){Map<String,String> fields=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->fields.put(e.getField(),e.getDefaultMessage()));return error(HttpStatus.BAD_REQUEST,"Validation failed",req,fields);}
 @ExceptionHandler({HttpMessageNotReadableException.class, IllegalArgumentException.class}) public ResponseEntity<ApiErrorResponse> invalid(Exception ex,HttpServletRequest req){return error(HttpStatus.BAD_REQUEST,"Invalid request data or enum value",req,Map.of());}
 @ExceptionHandler(DuplicateKeyException.class) public ResponseEntity<ApiErrorResponse> duplicate(DuplicateKeyException ex,HttpServletRequest req){return error(HttpStatus.CONFLICT,"A record with a unique field already exists",req,Map.of());}
 @ExceptionHandler(Exception.class) public ResponseEntity<ApiErrorResponse> unexpected(Exception ex,HttpServletRequest req){return error(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error",req,Map.of());}
}
