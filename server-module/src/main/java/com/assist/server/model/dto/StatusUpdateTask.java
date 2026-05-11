package com.assist.server.model.dto;

import com.assist.server.model.ApplicationStatus;
import lombok.Data;

@Data
public class StatusUpdateTask {
    private ApplicationStatus status;
    private String comment;
}
