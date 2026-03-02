package com.codewithcoffee.exceptions;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserAlreadyExistsException extends Exception {
    private int status;
    private String message;
}
