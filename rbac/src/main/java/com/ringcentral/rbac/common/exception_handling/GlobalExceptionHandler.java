package com.ringcentral.rbac.common.exception_handling;

import com.ringcentral.rbac.common.exception_handling.dto.ErrorResponse;
import com.ringcentral.rbac.common.exception_handling.exceptions.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DelegationNotAllowedException.class)
    public ResponseEntity<ErrorResponse> handleDelegationNotAllowed(DelegationNotAllowedException delegationNotAllowedException, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                delegationNotAllowedException.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
    }

    @ExceptionHandler(EmployeeAlreadyCheckedInException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeAlreadyCheckedIn(EmployeeAlreadyCheckedInException employeeAlreadyCheckedInException, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                employeeAlreadyCheckedInException.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(err);
    }
    @ExceptionHandler(EmployeeCannotBeOwnManagerException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeCanNotBeOwnManager(EmployeeCannotBeOwnManagerException employeeCannotBeOwnManager, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                employeeCannotBeOwnManager.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }
    @ExceptionHandler(EmployeeDoesNotExistException.class)
    public ResponseEntity<ErrorResponse> hanldeEmployeeDoesNotExist(EmployeeDoesNotExistException employeeDoesNotExist, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                employeeDoesNotExist.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
    }
    @ExceptionHandler(EmployeeNotCheckedInException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotCheckedIn(EmployeeNotCheckedInException employeeNotCheckedIn, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                employeeNotCheckedIn.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }
    @ExceptionHandler(LocatonDoesNotExistException.class)
    public ResponseEntity<ErrorResponse> handleLocationDoesNotExist(LocatonDoesNotExistException locatonDoesNotExist, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                locatonDoesNotExist.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
    }
    @ExceptionHandler(StartDateCanNotBeAfterEndDateException.class)
    public ResponseEntity<ErrorResponse> handleStartDateCanNotBeAfterEndDate(StartDateCanNotBeAfterEndDateException startDateCanNotBeAfterEndDate, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                startDateCanNotBeAfterEndDate.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }
    @ExceptionHandler(TimePeriodOverlapsWithExistingException.class)
    public ResponseEntity<ErrorResponse> handleTimePeriodOverlapsWithExisting(TimePeriodOverlapsWithExistingException timePeriodOverlapsWithExisting, HttpServletRequest request){
        ErrorResponse err=new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                timePeriodOverlapsWithExisting.getMessage(),
                LocalDateTime.now(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(err);
    }
}
