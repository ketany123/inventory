package com.inventory.exception;

import com.inventory.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceExistsException(
            ResourceAlreadyExistsException resourceAlreadyExistsException){

        ErrorResponseDto errorResponseDto= new ErrorResponseDto(
                LocalDateTime.now().toString(),
                409,
                "Resource is Already Exists",
                resourceAlreadyExistsException.getMessage()
        );

        return ResponseEntity.status(409).body(errorResponseDto);
    }


    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(
            ResourceNotFoundException resourceNotFoundException){

        ErrorResponseDto errorResponseDto= new ErrorResponseDto(
                LocalDateTime.now().toString(),
                404,
                "Resource Not Found",
                resourceNotFoundException.getMessage()
        );

        return ResponseEntity.status(404).body(errorResponseDto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodNotValidException(
            MethodArgumentNotValidException methodArgumentNotValidException){

        String errorMessage = methodArgumentNotValidException.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");

        ErrorResponseDto errorResponseDto= new ErrorResponseDto(
                LocalDateTime.now().toString(),
                400,
                "Invalid details",
                errorMessage
        );
        return ResponseEntity.status(400).body(errorResponseDto);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponseDto> handleInsufficientStock(
            InsufficientStockException exception) {

        ErrorResponseDto error = new ErrorResponseDto(
                LocalDateTime.now().toString(),
                409,
                "Conflict",
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }


}
