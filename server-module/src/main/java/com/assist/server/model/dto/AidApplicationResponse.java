package com.assist.server.model.dto;

import com.assist.server.model.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AidApplicationResponse {
    private Long id;
    private String offerTitle;
    private ApplicationStatus status;
    private String adminComment;
    private LocalDateTime updatedAt;
}
