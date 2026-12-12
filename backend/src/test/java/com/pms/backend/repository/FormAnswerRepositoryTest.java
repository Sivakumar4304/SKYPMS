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
class FormAnswerRepositoryTest {

    @Autowired
    private FormAnswerRepository formAnswerRepository;

    @Autowired
    private FormResponseRepository formResponseRepository;

    @Autowired
    private FormFieldRepository formFieldRepository;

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

    @Test
    void findByFormResponseIdTest() {

        User user = userRepository.save(User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email("answer@test.com")
                .password("password123")
                .role(Role.STUDENT)
                .build());

        Student student = studentRepository.save(Student.builder()
                .rollNumber("ANS001")
                .branch(Branch.AIML)
                .backlogs(0)
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(2004, 1, 1))
                .gender(Gender.MALE)
                .graduationYear(2027)
                .cgpa(8.56)
                .user(user)
                .build());

        Company company = companyRepository.save(
                Company.builder().name("Google").build());

        PlacementDrive drive = driveRepository.save(
                PlacementDrive.builder()
                        .company(company)
                        .role("Java Developer")
                        .jobPackage("10 LPA")
                        .deadline(LocalDateTime.now().plusDays(10))
                        .eligibleBranches(List.of(Branch.AIML))
                        .build());

        Form form = formRepository.save(
                Form.builder()
                        .title("Application Form")
                        .placementDrive(drive)
                        .build());

        FormField field = formFieldRepository.save(
                FormField.builder()
                        .form(form)
                        .label("Full Name")
                        .fieldType(FieldType.TEXT)
                        .displayOrder(1)
                        .build());

        FormResponse response = formResponseRepository.save(
                FormResponse.builder()
                        .form(form)
                        .student(student)
                        .build());

        formAnswerRepository.save(
                FormAnswer.builder()
                        .formResponse(response)
                        .formField(field)
                        .answer("Siva Kumar")
                        .build());

        List<FormAnswer> result =
                formAnswerRepository.findByFormResponseId(response.getId());

        assertEquals(1, result.size());
        assertEquals("Siva Kumar", result.get(0).getAnswer());
    }
}