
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
class ApplicationRepositoryTest {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PlacementDriveRepository driveRepository;

    private Student createStudent() {
        User user = userRepository.save(User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email("siva@app.test")
                .password("password123")
                .role(Role.STUDENT)
                .build());

        return studentRepository.save(Student.builder()
                .rollNumber("APP001")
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
        Company company = companyRepository.save(Company.builder()
                .name("Google")
                .build());

        return driveRepository.save(PlacementDrive.builder()
                .company(company)
                .role("Java Developer")
                .jobPackage("10 LPA")
                .deadline(LocalDateTime.now().plusDays(10))
                .minCgpa(7.0)
                .backlogRestrictions(0)
                .graduationYear(2027)
                .eligibleBranches(List.of(Branch.AIML))
                .build());
    }

    private Application createApplication(
            Student student,
            PlacementDrive drive,
            ApplicationStatus status) {

        return applicationRepository.save(Application.builder()
                .student(student)
                .drive(drive)
                .status(status)
                .build());
    }

    @Test
    void existsByStudentAndDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.APPLIED);

        assertTrue(applicationRepository.existsByStudentAndDrive(student, drive));
    }

    @Test
    void findByStudentTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.APPLIED);

        assertEquals(1, applicationRepository.findByStudent(student).size());
    }

    @Test
    void findByDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.APPLIED);

        assertEquals(1, applicationRepository.findByDrive(drive).size());
    }

    @Test
    void countSelectedStudentsTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.OFFERED);

        assertEquals(1, applicationRepository.countSelectedStudents());
    }

    @Test
    void getApplicationsPerDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.APPLIED);

        assertEquals(1, applicationRepository.getApplicationsPerDrive().size());
    }

    @Test
    void getApplicationsPerCompanyTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.APPLIED);

        assertEquals(1, applicationRepository.getApplicationsPerCompany().size());
    }

    @Test
    void countAppliedDrivesTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.APPLIED);

        assertEquals(1,
                applicationRepository.countAppliedDrives(student.getId()));
    }

    @Test
    void countRejectedApplicationsTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.REJECTED);

        assertEquals(1,
                applicationRepository.countRejectedApplications(student.getId()));
    }

    @Test
    void countSelectedApplicationsTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        createApplication(student, drive, ApplicationStatus.OFFERED);

        assertEquals(1,
                applicationRepository.countSelectedApplications(student.getId()));
    }
}
