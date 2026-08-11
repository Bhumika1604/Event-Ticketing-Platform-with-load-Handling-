package com.eventticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryDto {

    private Long id;

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Name too long")
    private String name;

    @Size(max = 500, message = "Description too long")
    private String description;

    private String icon;
}
