package com.roomify.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResponseApi <T> {

	    private boolean success;
	    private String message;
	    private T data;
	    private LocalDateTime timestamp;
}
