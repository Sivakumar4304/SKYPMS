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
class FormResponseRepositoryTest {

    @Autowired
    private FormResponseRepository formResponseRepository;

    @Autowired
    private FormRepository formRepository;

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
                .email("response@test.com")
                .password("password123")
                .role(Role.STUDENT)
                .build());

        return studentRepository.save(Student.builder()
                .rollNumber("RESP001")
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

    private Form createForm() {

        Company company = companyRepository.save(
                Company.builder()
                        .name("Google")
                        .build());

        PlacementDrive drive = driveRepository.save(
                PlacementDrive.builder()
                        .company(company)
                        .role("Java Developer")
                        .jobPackage("10 LPA")
                        .deadline(LocalDateTime.now().plusDays(10))
                        .eligibleBranches(List.of(Branch.AIML))
                        .build());

        return formRepository.save(Form.builder()
                .title("Application Form")
                .placementDrive(drive)
                .build());
    }

    private FormResponse createResponse(Form form, Student student) {

        return formResponseRepository.save(
                FormResponse.builder()
                        .form(form)
                        .student(student)
                        .build());
    }

    @Test
    void findByFormIdTest() {

        Form form = createForm();
        Student student = createStudent();

        createResponse(form, student);

        List<FormResponse> result =
                formResponseRepository.findByFormId(form.getId());

        assertEquals(1, result.size());
    }

    @Test
    void findByStudentIdTest() {

        Form form = createForm();
        Student student = createStudent();

        createResponse(form, student);

        List<FormResponse> result =
                formResponseRepository.findByStudentId(student.getId());

        assertEquals(1, result.size());
    }

    @Test
    void findByFormIdAndStudentIdTest() {

        Form form = createForm();
        Student student = createStudent();

        createResponse(form, student);

        assertTrue(formResponseRepository
                .findByFormIdAndStudentId(
                        form.getId(), student.getId())
                .isPresent());
    }
}