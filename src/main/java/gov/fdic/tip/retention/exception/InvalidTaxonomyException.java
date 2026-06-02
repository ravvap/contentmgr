package gov.fdic.tip.retention.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class InvalidTaxonomyException extends RuntimeException {
    public InvalidTaxonomyException(String message) { super(message); }
}