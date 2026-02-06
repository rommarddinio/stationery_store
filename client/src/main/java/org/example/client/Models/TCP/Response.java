package org.example.client.Models.TCP;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.client.Enums.ResponseStatus;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Response {
    private ResponseStatus responseStatus;
    private String responseMessage;
    private String responseData;
}
