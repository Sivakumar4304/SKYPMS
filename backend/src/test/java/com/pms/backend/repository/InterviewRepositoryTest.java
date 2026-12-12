package com.pms.backend.repository;

import com.pms.backend.entity.*;
import com.pms.backend.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class InterviewRepositoryTest {

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PlacementDriveRepository driveRepository;

    private Student createStudent() {
        User user = userRepository.save(User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email("interview@test.com")
                .password("password123")
                .role(Role.STUDENT)
                .build());

        return studentRepository.save(Student.builder()
                .rollNumber("INT001")
                .branch(Branch.AIML)
                .backlogs(0)
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(2004, 1, 1))
                .gender(Gender.MALE)
                .graduationYear(2027)
                .cgpa(8.56)
                .user(user)
                .build());
    }

    private PlacementDrive createDrive() {
        Company company = companyRepository.save(
                Company.builder().name("Google").build());

        return driveRepository.save(PlacementDrive.builder()
                .company(company)
                .role("Java Developer")
                .jobPackage("10 LPA")
                .deadline(LocalDateTime.now().plusDays(10))
                .eligibleBranches(List.of(Branch.AIML))
                .build());
    }

    private Interview createInterview(Student student, PlacementDrive drive) {
        return interviewRepository.save(Interview.builder()
                .student(student)
                .drive(drive)
                .date(LocalDateTime.now().plusDays(2))
                .mode(InterviewMode.values()[0])
                .build());
    }

    @Test
    void findByStudentTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createInterview(student, drive);

        assertEquals(1, interviewRepository.findByStudent(student).size());
    }

    @Test
    void findByDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createInterview(student, drive);

        assertEquals(1, interviewRepository.findByDrive(drive).size());
    }

    @Test
    void findByStatusTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createInterview(student, drive);

        assertEquals(1, interviewRepository
                .findByStatus(InterviewStatus.SCHEDULED).size());
    }

    @Test
    void existsByStudentAndDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createInterview(student, drive);

        assertTrue(interviewRepository
                .existsByStudentAndDrive(student, drive));
    }
}