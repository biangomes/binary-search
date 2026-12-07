package br.beanascigom.binarysearch.exception;

public class ExternalApiResponseException extends ExternalApiException {

    public ExternalApiResponseException(String message) {
        super(message);
    }

    public ExternalApiResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
