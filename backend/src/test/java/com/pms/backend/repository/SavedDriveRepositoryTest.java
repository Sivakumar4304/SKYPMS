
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
class SavedDriveRepositoryTest {

    @Autowired
    private SavedDriveRepository savedDriveRepository;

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
                .email("saved@test.com")
                .password("password123")
                .role(Role.STUDENT)
                .build());

        return studentRepository.save(Student.builder()
                .rollNumber("SAVE001")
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

    private SavedDrive saveDrive(Student student, PlacementDrive drive) {
        return savedDriveRepository.save(SavedDrive.builder()
                .student(student)
                .placementDrive(drive)
                .build());
    }

    @Test
    void findByStudentOrderBySavedAtDescTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        saveDrive(student, drive);

        List<SavedDrive> result =
                savedDriveRepository.findByStudent_IdOrderBySavedAtDesc(
                        student.getId());

        assertEquals(1, result.size());
    }

    @Test
    void findByStudentAndDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        saveDrive(student, drive);

        assertTrue(savedDriveRepository
                .findByStudent_IdAndPlacementDrive_Id(
                        student.getId(), drive.getId()).isPresent());
    }

    @Test
    void existsByStudentAndDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        saveDrive(student, drive);

        assertTrue(savedDriveRepository
                .existsByStudent_IdAndPlacementDrive_Id(
                        student.getId(), drive.getId()));
    }

    @Test
    void deleteByStudentAndDriveTest() {
        Student student = createStudent();
        PlacementDrive drive = createDrive();

        saveDrive(student, drive);

        savedDriveRepository.deleteByStudent_IdAndPlacementDrive_Id(
                student.getId(), drive.getId());

        assertFalse(savedDriveRepository
                .existsByStudent_IdAndPlacementDrive_Id(
                        student.getId(), drive.getId()));
    }
}
