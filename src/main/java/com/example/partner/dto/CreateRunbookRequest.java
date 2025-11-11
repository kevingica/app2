package com.example.partner.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CreateRunbookRequest {
    private Long serviceId;
    @NotBlank
    private String title;
    private String markdown;
    private String severity;
}
