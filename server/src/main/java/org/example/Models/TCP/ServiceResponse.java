package org.example.Models.TCP;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.example.Enums.ResponseStatus;

@Getter
@Setter
@AllArgsConstructor
public class ServiceResponse<T> {
    private ResponseStatus status;
    private String message;
    private T data;
}
