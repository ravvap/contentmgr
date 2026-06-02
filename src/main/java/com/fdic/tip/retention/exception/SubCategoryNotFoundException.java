package com.fdic.tip.retention.exception;

import java.util.UUID;

public class SubCategoryNotFoundException extends RuntimeException {
    public SubCategoryNotFoundException(UUID id) {
        super("SubCategory not found or inactive: " + id);
    }
}
