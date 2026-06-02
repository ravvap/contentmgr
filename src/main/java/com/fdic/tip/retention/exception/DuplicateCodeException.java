package com.fdic.tip.retention.exception;

public class DuplicateCodeException extends RuntimeException {
    public DuplicateCodeException(String resource, String code) {
        super(resource + " with code '" + code + "' already exists");
    }
}
