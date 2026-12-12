
package com.pms.backend.repository;

import com.pms.backend.entity.*;
import com.pms.backend.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class OfferLetterRepositoryTest {

    @Autowired
    private OfferLetterRepository offerLetterRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    private Student createStudent(String email, String rollNumber) {
        User user = userRepository.save(User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email(email)
                .password("password123")
                .role(Role.STUDENT)
                .build());

        return studentRepository.save(Student.builder()
                .rollNumber(rollNumber)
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

    private Company createCompany(String name) {
        return companyRepository.save(
                Company.builder().name(name).build());
    }

    private OfferLetter createOffer(
            Student student,
            Company company,
            BigDecimal salary,
            OfferLetterStatus status) {

        return offerLetterRepository.save(OfferLetter.builder()
                .student(student)
                .company(company)
                .offerLetterUrl("https://example.com/offer.pdf")
                .salary(salary)
                .joiningDate(LocalDate.of(2027, 7, 1))
                .status(status)
                .build());
    }

    @Test
    void findByStudentIdTest() {
        Student student = createStudent("offer1@test.com", "OFF001");
        Company company = createCompany("Google");

        createOffer(student, company,
                new BigDecimal("1000000"), OfferLetterStatus.VERIFIED);

        assertEquals(1,
                offerLetterRepository.findByStudentId(student.getId()).size());
    }

    @Test
    void findByStatusTest() {
        Student student = createStudent("offer2@test.com", "OFF002");
        Company company = createCompany("Amazon");

        createOffer(student, company,
                new BigDecimal("1200000"), OfferLetterStatus.VERIFIED);

        assertEquals(1,
                offerLetterRepository.findByStatus(OfferLetterStatus.VERIFIED).size());
    }

    @Test
    void findByCompanyIdTest() {
        Student student = createStudent("offer3@test.com", "OFF003");
        Company company = createCompany("Microsoft");

        createOffer(student, company,
                new BigDecimal("1500000"), OfferLetterStatus.VERIFIED);

        assertEquals(1,
                offerLetterRepository.findByCompanyId(company.getId()).size());
    }

    @Test
    void existsByIdAndStudentIdTest() {
        Student student = createStudent("offer4@test.com", "OFF004");
        Company company = createCompany("Infosys");

        OfferLetter offer = createOffer(student, company,
                new BigDecimal("600000"), OfferLetterStatus.PENDING);

        assertTrue(offerLetterRepository
                .existsByIdAndStudentId(offer.getId(), student.getId()));
    }

    @Test
    void findHighestPackageTest() {
        Student student = createStudent("offer5@test.com", "OFF005");
        Company company = createCompany("TCS");

        createOffer(student, company,
                new BigDecimal("800000"), OfferLetterStatus.VERIFIED);
        createOffer(student, company,
                new BigDecimal("1200000"), OfferLetterStatus.VERIFIED);

        assertEquals(0, new BigDecimal("1200000")
                .compareTo(offerLetterRepository
                        .findHighestPackage(OfferLetterStatus.VERIFIED)));
    }

    @Test
    void findAveragePackageTest() {
        Student student = createStudent("offer6@test.com", "OFF006");
        Company company = createCompany("Wipro");

        createOffer(student, company,
                new BigDecimal("800000"), OfferLetterStatus.VERIFIED);
        createOffer(student, company,
                new BigDecimal("1200000"), OfferLetterStatus.VERIFIED);

        assertEquals(0, new BigDecimal("1000000")
                .compareTo(offerLetterRepository
                        .findAveragePackage(OfferLetterStatus.VERIFIED)));
    }

    @Test
    void countOffersByStatusTest() {
        Student student = createStudent("offer7@test.com", "OFF007");
        Company company = createCompany("Accenture");

        createOffer(student, company,
                new BigDecimal("700000"), OfferLetterStatus.VERIFIED);
        createOffer(student, company,
                new BigDecimal("900000"), OfferLetterStatus.VERIFIED);

        assertEquals(2,
                offerLetterRepository.countOffersByStatus(OfferLetterStatus.VERIFIED));
    }

    @Test
    void countPlacedStudentsTest() {
        Student student = createStudent("offer8@test.com", "OFF008");
        Company company = createCompany("Deloitte");

        createOffer(student, company,
                new BigDecimal("1000000"), OfferLetterStatus.VERIFIED);
        createOffer(student, company,
                new BigDecimal("1200000"), OfferLetterStatus.VERIFIED);

        assertEquals(1,
                offerLetterRepository.countPlacedStudents(OfferLetterStatus.VERIFIED));
    }

    @Test
    void findCompanyWiseHiringTest() {
        Student student = createStudent("offer9@test.com", "OFF009");
        Company company = createCompany("Oracle");

        createOffer(student, company,
                new BigDecimal("1000000"), OfferLetterStatus.VERIFIED);

        List<Object[]> result = offerLetterRepository
                .findCompanyWiseHiring(OfferLetterStatus.VERIFIED);

        assertEquals(1, result.size());
        assertEquals("Oracle", result.get(0)[1]);
        assertEquals(1L, ((Number) result.get(0)[2]).longValue());
    }

    @Test
    void findOffersPerStudentTest() {
        Student student = createStudent("offer10@test.com", "OFF010");
        Company company = createCompany("IBM");

        createOffer(student, company,
                new BigDecimal("900000"), OfferLetterStatus.VERIFIED);
        createOffer(student, company,
                new BigDecimal("1100000"), OfferLetterStatus.VERIFIED);

        List<Object[]> result = offerLetterRepository
                .findOffersPerStudent(OfferLetterStatus.VERIFIED);

        assertEquals(1, result.size());
        assertEquals(2L, ((Number) result.get(0)[1]).longValue());
    }

    @Test
    void findBranchWisePlacementsTest() {
        Student student = createStudent("offer11@test.com", "OFF011");
        Company company = createCompany("Capgemini");

        createOffer(student, company,
                new BigDecimal("800000"), OfferLetterStatus.VERIFIED);

        List<Object[]> result = offerLetterRepository
                .findBranchWisePlacements(OfferLetterStatus.VERIFIED);

        assertEquals(1, result.size());
        assertEquals(Branch.AIML, result.get(0)[0]);
        assertEquals(1L, ((Number) result.get(0)[1]).longValue());
    }
}
