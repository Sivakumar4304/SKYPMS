package com.pms.backend.repository;

import com.pms.backend.entity.Skill;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class SkillRepositoryTest {

    @Autowired
    private SkillRepository skillRepository;

    @Test
    void findByNameTest() {

        Skill skill = skillRepository.save(
                Skill.builder()
                        .name("Java")
                        .build()
        );

        assertTrue(skillRepository.findByName("Java").isPresent());
    }
}