package com.github.diegopacheco.rentalcar.web;

import com.github.diegopacheco.rentalcar.common.ConflictException;
import com.github.diegopacheco.rentalcar.common.InvalidRequestException;
import com.github.diegopacheco.rentalcar.common.NotFoundException;
import com.github.diegopacheco.rentalcar.logging.AppLogger;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrors {

    private static final AppLogger log = AppLogger.of(ApiErrors.class);

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    ProblemDetail conflict(ConflictException e) {
        return problem(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    ProblemDetail invalid(InvalidRequestException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String detail) {
        log.warn("request rejected", Map.of("status", status.value(), "detail", detail));
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}
