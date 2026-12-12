package com.pms.backend.repository;

import com.pms.backend.entity.Interview;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.entity.Student;
import com.pms.backend.enums.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByStudent(Student student);

    List<Interview> findByDrive(PlacementDrive drive);

    List<Interview> findByStatus(InterviewStatus status);

    boolean existsByStudentAndDrive(Student student, PlacementDrive drive);
}