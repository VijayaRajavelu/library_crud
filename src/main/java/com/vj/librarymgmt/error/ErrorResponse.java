package com.vj.librarymgmt.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@Builder //newly added
@JsonInclude(JsonInclude.Include.NON_NULL) // This is the key
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    private Map<String, String> fieldErrors; // <-- NEW // Optional
}

//timestamp – when the error occurred.
//status – HTTP status code (e.g., 404).
//error – status phrase (e.g., "Not Found").
//message – custom message (from exception).
//path – the URL path where the error occurred.