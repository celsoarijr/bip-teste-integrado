package com.example.backend.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("1. ResourceNotFoundException -> 404 Not Found")
    void testHandleResourceNotFound() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Resource Not Found"));
    }

    @Test
    @DisplayName("2. IllegalArgumentException -> 400 Bad Request")
    void testHandleIllegalArgument() throws Exception {
        mockMvc.perform(get("/test/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("3. MethodArgumentNotValidException -> 400 Bad Request (Validation)")
    void testHandleValidationException() throws Exception {
        // Triggering this manually via controller as standalone setup validation requires extra config
        mockMvc.perform(get("/test/validation-error"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.details.field").value("must not be null"));
    }

    @Test
    @DisplayName("4. HttpMessageNotReadableException -> 400 Bad Request (Malformed JSON)")
    void testHandleMalformedJson() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Malformed JSON request"));
    }

    @Test
    @DisplayName("5. MethodArgumentTypeMismatchException -> 400 Bad Request (Type Mismatch)")
    void testHandleTypeMismatch() throws Exception {
        // Sending "abc" to an endpoint expecting a Long
        mockMvc.perform(get("/test/type-mismatch/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Argument Type Mismatch"))
                .andExpect(jsonPath("$.message").value("The parameter 'id' of value 'abc' could not be converted to type 'Long'"));
    }

    @Test
    @DisplayName("6. HttpRequestMethodNotSupportedException -> 405 Method Not Allowed")
    void testHandleMethodNotSupported() throws Exception {
        // Sending POST to a GET endpoint
        mockMvc.perform(post("/test/not-found"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.error").value("Method Not Allowed"));
    }

    @Test
    @DisplayName("7. DataIntegrityViolationException -> 409 Conflict")
    void testHandleDataIntegrityViolation() throws Exception {
        mockMvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Database Conflict"));
    }

    @Test
    @DisplayName("8. Exception -> 500 Internal Server Error")
    void testHandleGenericException() throws Exception {
        mockMvc.perform(get("/test/internal-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"));
    }

    /**
     * Dummy Controller to trigger exceptions
     */
    @RestController
    @RequestMapping("/test")
    static class TestController {

        @GetMapping("/not-found")
        public void throwNotFound() {
            throw new ResourceNotFoundException("Resource missing");
        }

        @GetMapping("/bad-request")
        public void throwBadRequest() {
            throw new IllegalArgumentException("Invalid argument");
        }

        @GetMapping("/conflict")
        public void throwConflict() {
            throw new DataIntegrityViolationException("Constraint violation");
        }

        @GetMapping("/internal-error")
        public void throwInternalError() {
            throw new RuntimeException("Something went wrong");
        }

        @GetMapping("/type-mismatch/{id}")
        public void typeMismatch(@PathVariable final Long id) {
            // Spring will throw MethodArgumentTypeMismatchException before entering here if ID is not Long
        }

        @PostMapping("/body")
        public void body(@RequestBody final Map<String, String> body) {
            // Changed from String to Map<String, String>
            // This forces Jackson to attempt parsing the JSON.
            // If JSON is malformed, Jackson throws HttpMessageNotReadableException.
        }

        @GetMapping("/validation-error")
        public void throwValidationError() throws NoSuchMethodException, MethodArgumentNotValidException {
            // Manually constructing the exception to simulate a validation failure
            final BindingResult bindingResult = mock(BindingResult.class);
            final FieldError fieldError = new FieldError("object", "field", "must not be null");
            when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

            // Mocking MethodParameter
            final MethodParameter methodParameter = new MethodParameter(this.getClass().getMethod("throwValidationError"), -1);
            throw new MethodArgumentNotValidException(methodParameter, bindingResult);
        }
    }
}