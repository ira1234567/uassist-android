package com.assist.server.model.dto;

import com.assist.server.model.AidCategory;
import com.assist.server.model.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class AidOfferResponse {
    private Long id;
    private String title;
    private String description;
    private AidCategory category;
    private LocalDate endDate;
    private ApplicationStatus userStatus;
}
