package org.example.orderdepartment.common;

import lombok.Getter;

@Getter
public class ErrorOrderResponse implements WebClientResponse{

    private final String message;

    public ErrorOrderResponse(String message) {
        this.message = message;
    }
}
