
package com.pms.backend.repository;

import com.pms.backend.entity.Student;
import com.pms.backend.entity.User;
import com.pms.backend.enums.Branch;
import com.pms.backend.enums.Gender;
import com.pms.backend.enums.Role;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    private Student createStudent(String rollNumber, String email) {

        User user = User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email(email)
                .password("password123")
                .role(Role.STUDENT)
                .build();

        userRepository.save(user);

        return Student.builder()
                .rollNumber(rollNumber)
                .branch(Branch.AIML)
                .backlogs(0)
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(2004, 1, 1))
                .gender(Gender.MALE)
                .graduationYear(2027)
                .cgpa(8.56)
                .user(user)
                .build();
    }

    @Test
    void findByRollNumberTest() {
        studentRepository.save(
                createStudent("22A91A0001", "siva1@test.com"));

        Optional<Student> result =
                studentRepository.findByRollNumber("22A91A0001");

        assertTrue(result.isPresent());
        assertEquals(8.56, result.get().getCgpa());
    }

    @Test
    void existsByRollNumberTest() {
        studentRepository.save(
                createStudent("22A91A0002", "siva2@test.com"));

        assertTrue(studentRepository.existsByRollNumber("22A91A0002"));
        assertFalse(studentRepository.existsByRollNumber("UNKNOWN"));
    }

    @Test
    void findByUserTest() {
        Student student = studentRepository.save(
                createStudent("22A91A0003", "siva3@test.com"));

        Optional<Student> result =
                studentRepository.findByUser(student.getUser());

        assertTrue(result.isPresent());
        assertEquals("22A91A0003", result.get().getRollNumber());
    }

    @Test
    void findByUserEmailTest() {
        studentRepository.save(
                createStudent("22A91A0004", "siva4@test.com"));

        Optional<Student> result =
                studentRepository.findByUser_Email("siva4@test.com");

        assertTrue(result.isPresent());
        assertEquals("22A91A0004", result.get().getRollNumber());
    }

    @Test
    void findByGraduationYearTest() {
        studentRepository.save(
                createStudent("22A91A0005", "siva5@test.com"));

        List<Student> result =
                studentRepository.findByGraduationYear(2027);

        assertEquals(1, result.size());
    }

    @Test
    void findDistinctGraduationYearsTest() {
        studentRepository.save(
                createStudent("22A91A0006", "siva6@test.com"));

        List<Integer> result =
                studentRepository.findDistinctGraduationYears();

        assertTrue(result.contains(2027));
    }

    @Test
    void findAverageCgpaTest() {
        studentRepository.save(
                createStudent("22A91A0007", "siva7@test.com"));

        double average = studentRepository.findAverageCgpa();

        assertEquals(8.56, average, 0.01);
    }
}
