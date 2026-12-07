package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.Teacher;
import com.example.security_demo.entities.User;
import com.example.security_demo.entities.enums.Role;
import com.example.security_demo.repositories.StudentRepository;
import com.example.security_demo.repositories.TeacherRepository;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.abstracts.TeacherService;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;
import com.example.security_demo.services.mappers.StudentMapper;
import com.example.security_demo.services.mappers.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherMapper teacherMapper;

    @Override
    @Transactional
    public TeacherResponse createTeacher(TeacherCreateRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(()->new RuntimeException("user not found"));

        if(teacherRepository.existsByUser_Id(request.getUserId())){
            throw new RuntimeException("Student already exists for this user");
        }
        if(user.getRole() != Role.TEACHER){
            throw new RuntimeException("User must have TEACHER role");
        }

        Teacher teacher = teacherMapper.toEntity(request);
        teacher.setUser(user);

        return teacherMapper.toResponse(teacherRepository.save(teacher));
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherById(Long id) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(()->new RuntimeException("teacher not found"));

        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherResponse> getAllTeachers() {

        List<Teacher> teachers = teacherRepository.findAll();

        return teachers.stream().map(teacherMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public TeacherResponse updateTeacher(Long id, TeacherUpdateRequest request) {

        Teacher teacher = teacherRepository.findById(id).orElseThrow(()-> new RuntimeException("teacher not found"));

        teacherMapper.updateEntity(request,teacher);

        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("teacher not found"));
        teacherRepository.delete(teacher);
    }
}
