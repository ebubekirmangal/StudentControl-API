package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.Student;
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
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request) {


        User user = userRepository.findById(request.getUserId())
                .orElseThrow(()-> new RuntimeException("user not found"));

        if(studentRepository.findByUser_Id(user.getId()).isPresent()){
            throw new RuntimeException("Student already exists for this user");
        }
        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("User must have STUDENT role");
        }
        if (studentRepository.findByUser_Id(request.getUserId()).isPresent()){
            throw new RuntimeException("Student already exists for this user");
        }
        Student newStudent  =studentMapper.toEntity(request);
        newStudent.setStudentNumber(user.getId().toString());
        newStudent.setUser(user);


        return studentMapper.toResponse(studentRepository.save(newStudent));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student =studentRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Student not found"));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        List<Student> students=studentRepository.findAll();

       return students.stream().map(studentMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {

       Student student = studentRepository.findById(id)
               .orElseThrow(()-> new RuntimeException("student not found"));
       studentMapper.updateEntity(request,student);
       return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("There are no students to begin with"));
        studentRepository.delete(student);
    }
}
