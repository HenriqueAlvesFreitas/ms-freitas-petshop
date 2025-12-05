package br.com.freitas_petshop.exceptions.valueObjectsExceptions;


public class PhoneValidationException extends RuntimeException{
    private final String value;

    public PhoneValidationException(String message, String value) {
        super(message);
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
