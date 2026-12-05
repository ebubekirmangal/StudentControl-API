package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;

import java.util.List;

public interface TeacherService {

    TeacherResponse createTeacher(TeacherCreateRequest request);

    TeacherResponse getTeacherById(Long id);

    List<TeacherResponse> getAllTeachers();

    TeacherResponse updateTeacher(Long id, TeacherUpdateRequest request);

    void deleteTeacher(Long id);
}
