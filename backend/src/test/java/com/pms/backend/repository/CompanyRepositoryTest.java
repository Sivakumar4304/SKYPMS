
package com.pms.backend.repository;

import com.pms.backend.entity.Company;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CompanyRepositoryTest {

    @Autowired
    private CompanyRepository companyRepository;

    private Company createCompany() {
        return Company.builder()
                .name("Google")
                .website("https://google.com")
                .location("Hyderabad")
                .description("Technology company")
                .build();
    }

    @Test
    void findByNameIgnoreCaseTest() {
        companyRepository.save(createCompany());

        Optional<Company> result =
                companyRepository.findByNameIgnoreCase("google");

        assertTrue(result.isPresent());
        assertEquals("Google", result.get().getName());
    }

    @Test
    void existsByNameIgnoreCaseTest() {
        companyRepository.save(createCompany());

        assertTrue(companyRepository.existsByNameIgnoreCase("GOOGLE"));
        assertFalse(companyRepository.existsByNameIgnoreCase("Microsoft"));
    }
}
