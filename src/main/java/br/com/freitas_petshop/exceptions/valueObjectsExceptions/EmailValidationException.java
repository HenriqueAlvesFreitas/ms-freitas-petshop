package br.com.freitas_petshop.exceptions.valueObjectsExceptions;


public class EmailValidationException extends RuntimeException{
    private final String value;

    public EmailValidationException(String message, String value) {
        super(message);
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
