package ro.bonatiu.internship.exception;

// Excepție proprie: o aruncăm când cineva cere ceva ce nu există (ex: compania cu id 999)
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
