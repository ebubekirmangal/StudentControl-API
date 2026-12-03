package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.User;
import com.example.security_demo.entities.enums.Role;
import com.example.security_demo.repositories.StudentRepository;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.abstracts.StudentService;
import com.example.security_demo.services.dtos.requests.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.StudentUpdateRequest;
import com.example.security_demo.services.dtos.response.StudentResponse;
import com.example.security_demo.services.mappers.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentMapper studentMapper;

    @Override
    public StudentResponse createStudent(StudentCreateRequest request) {

//        User user = userRepository.findById(request.getUserId())
//                .orElseThrow(()-> new RuntimeException("User not found"));
//
//        if(user.getRole() != Role.STUDENT){
//            throw new RuntimeException("User must hace STUDENT role");
//        }
//
//        if(studentRepository.findByUser_Id(user.getId()).isPresent()){
//            throw new RuntimeException("Student already exists for this user");
//        }

        return null;
    }

    @Override
    public StudentResponse getStudentById(Long id) {
        return null;
    }

    @Override
    public List<StudentResponse> getAllStudents() {
        return List.of();
    }

    @Override
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteStudent(Long id) {

    }
}
