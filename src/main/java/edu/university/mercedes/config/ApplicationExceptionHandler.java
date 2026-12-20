package edu.university.mercedes.config;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApplicationExceptionHandler {
    private final MessageSource messages;
    public ApplicationExceptionHandler(MessageSource messages) { this.messages = messages; }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    public ProblemDetail invalid(Exception exception) { return problem(HttpStatus.BAD_REQUEST, "invalidInput"); }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail conflict(IllegalStateException exception) { return problem(HttpStatus.CONFLICT, "operationFailed"); }

    private ProblemDetail problem(HttpStatus status, String code) {
        var detail = ProblemDetail.forStatusAndDetail(status, messages.getMessage(code, null, LocaleContextHolder.getLocale()));
        detail.setProperty("code", code);
        return detail;
    }
}
