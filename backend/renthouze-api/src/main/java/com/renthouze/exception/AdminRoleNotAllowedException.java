
package com.renthouze.exception;

public class AdminRoleNotAllowedException extends RuntimeException {

    public AdminRoleNotAllowedException(String message) {
        super(message);
    }
}
