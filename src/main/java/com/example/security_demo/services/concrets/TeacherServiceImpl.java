package com.example.security_demo.services.concrets;

import com.example.security_demo.services.abstracts.TeacherService;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {
    @Override
    public TeacherResponse createTeacher(TeacherCreateRequest request) {
        return null;
    }

    @Override
    public TeacherResponse getTeacherById(Long id) {
        return null;
    }

    @Override
    public List<TeacherResponse> getAllTeachers() {
        return List.of();
    }

    @Override
    public TeacherResponse updateTeacher(Long id, TeacherUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteTeacher(Long id) {

    }
}
