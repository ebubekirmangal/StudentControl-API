package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.StudentUpdateRequest;
import com.example.security_demo.services.dtos.response.StudentResponse;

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

    // Öğrenci silme
    void deleteStudent(Long id);
}
