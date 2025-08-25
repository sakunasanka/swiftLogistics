package com.swiftlogic.esb.Models;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ServiceResponse {
    private boolean success;
    private String message;

    public static ServiceResponse success(String message) {
        return new ServiceResponse(true, message);
    }

    public static ServiceResponse failure(String message) {
        return new ServiceResponse(false, message);
    }
}

