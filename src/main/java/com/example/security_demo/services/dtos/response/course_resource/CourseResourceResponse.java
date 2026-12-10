package com.example.security_demo.services.dtos.response.course_resource;

import com.example.security_demo.entities.enums.ResourceType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseResourceResponse {

    private Long id;

    private Long courseId;

    private String courseName;

    private String title;

    private String description;

    private String resourceUrl;

    private ResourceType resourceType;

    private LocalDateTime createdAt;
}
