package com.example.security_demo.repositories;

import com.example.security_demo.entities.LessonSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonSessionRepository extends JpaRepository<LessonSession, Long> {

    List<LessonSession> findAllByCourse_IdOrderByStartDateTimeAsc(Long courseId);
}
