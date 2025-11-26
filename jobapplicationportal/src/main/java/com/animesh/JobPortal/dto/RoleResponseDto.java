package com.animesh.JobPortal.dto;

import lombok.Data;

@Data
public class RoleResponseDto {

    private Long id;
    private String name;
    private String description;

    @Override
    public String toString() {
        return "RoleResponseDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
