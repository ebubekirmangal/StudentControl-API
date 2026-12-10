package com.example.security_demo.services.dtos.requests.course_resource;

import com.example.security_demo.entities.enums.ResourceType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseResourceUpdateRequest {

    private String title;

    private String description;

    private String resourceUrl;

    private ResourceType resourceType;
}
