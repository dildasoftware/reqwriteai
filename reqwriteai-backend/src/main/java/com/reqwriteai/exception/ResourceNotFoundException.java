package com.reqwriteai.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, String id) {
        super(resource + " bulunamadı: " + id);
    }

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " bulunamadı: " + id);
    }
}
