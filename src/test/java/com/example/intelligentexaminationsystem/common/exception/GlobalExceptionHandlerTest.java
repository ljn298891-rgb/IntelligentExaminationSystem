package com.example.intelligentexaminationsystem.common.exception;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void validationErrorsAreWrappedInApiResponse() {
        BindException exception = new BindException(new Object(), "request");
        exception.addError(new FieldError("request", "username", "must not be blank"));

        var response = handler.handleValidationException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(ApiResponse.fail("username: must not be blank"));
    }

    @Test
    void frameworkErrorResponsesKeepTheirStatusAndDetail() {
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND, "question not found");

        var response = handler.handleResponseStatusException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(response.getBody().getDetail()).contains("question not found");
    }
}
