package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.student.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentMeUpdateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentUpdateRequest;
import com.example.security_demo.services.dtos.response.student.StudentResponse;

import java.util.List;

public interface StudentService {

    // Öğrenci oluşturma
    StudentResponse createStudent(StudentCreateRequest request);

    // ID ile öğrenci getirme
    StudentResponse getStudentById(Long id);

    // Tüm öğrencileri listeleme
    List<StudentResponse> getAllStudents();

    // Öğrenci güncelleme
    StudentResponse updateStudent(Long id, StudentUpdateRequest request);

    void deactivateStudent(Long id);

    void activateStudent(Long id);

    StudentResponse getMyProfile();

    StudentResponse updateMyProfile(StudentMeUpdateRequest request);
}
