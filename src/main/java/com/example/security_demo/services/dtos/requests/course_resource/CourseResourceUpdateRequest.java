package com.example.security_demo.services.dtos.requests.course_resource;

import com.example.security_demo.entities.enums.ResourceType;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseResourceUpdateRequest {

    @Size(min = 1, max = 150)
    private String title;

    @Size(max = 1000)
    private String description;

    @Size(max = 2048)
    private String resourceUrl;

    private ResourceType resourceType;
}
