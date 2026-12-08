package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Teacher;
import com.example.security_demo.entities.User;
import com.example.security_demo.entities.enums.Role;
import com.example.security_demo.repositories.TeacherRepository;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.abstracts.TeacherService;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;
import com.example.security_demo.services.mappers.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public TeacherResponse createTeacher(TeacherCreateRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.TEACHER);
        user.setEnabled(true);

        userRepository.save(user);

        Teacher teacher = teacherMapper.toEntity(request);
        teacher.setUser(user);

        Teacher savedTeacher = teacherRepository.save(teacher);

        return teacherMapper.toResponse(savedTeacher);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherById(Long id) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("teacher not found"));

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

        Teacher teacher = teacherRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("teacher not found"));

        teacherMapper.updateEntity(request,teacher);

        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("teacher not found"));
        teacherRepository.delete(teacher);
        //TODO ilişki kontrollü silme
    }
}
