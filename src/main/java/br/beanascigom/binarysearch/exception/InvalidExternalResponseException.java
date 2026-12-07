package br.beanascigom.binarysearch.exception;

public class InvalidExternalResponseException extends ExternalApiException {

    public InvalidExternalResponseException(String message) {
        super(message);
    }

    public InvalidExternalResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
