package se.linda.library.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class GlobalExceptionHandlerTest {

    @Test
    public void handleDuplicateException_return409() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        DuplicateItemException exception = new DuplicateItemException("Book already exists (id 5)");

        ResponseEntity<ErrorResponse> response = handler.handleDuplicateItem(exception);

        assertEquals(409, response.getStatusCode().value());
        assertEquals("Book already exists (id 5)", response.getBody().message());
        assertEquals(409, response.getBody().status());
    }
}