package com.example.partner.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CreateServiceRequest {
    @NotBlank
    private String name;
    private String owner;
    private String description;
}
