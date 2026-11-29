package se.linda.library.exception;

public class DuplicateItemException extends RuntimeException{
    public DuplicateItemException(String message) {
        super(message);
    }
}
