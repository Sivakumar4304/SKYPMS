
package com.pms.backend.controller;

import com.pms.backend.dto.CollegeResultResponse;
import com.pms.backend.dto.request.CreateStudentRequest;
import com.pms.backend.dto.request.UpdateStudentRequest;
import com.pms.backend.dto.response.StudentResponse;
import com.pms.backend.entity.Skill;
import com.pms.backend.repository.SkillRepository;
import com.pms.backend.service.CollegeResultService;
import com.pms.backend.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;

    @Mock
    private CollegeResultService collegeResultService;

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private StudentController studentController;

    @Test
    void getAllSkillsTest() {
        Skill java = mock(Skill.class);
        Skill python = mock(Skill.class);

        when(java.getName()).thenReturn("Java");
        when(python.getName()).thenReturn("Python");
        when(skillRepository.findAll()).thenReturn(List.of(python, java));

        List<String> result = studentController.getAllSkills();

        assertEquals(List.of("Java", "Python"), result);
        verify(skillRepository).findAll();
    }

    @Test
    void createProfileTest() {
        CreateStudentRequest request = mock(CreateStudentRequest.class);
        StudentResponse response = mock(StudentResponse.class);

        when(studentService.createProfile(request)).thenReturn(response);

        assertEquals(response, studentController.createProfile(request));
        verify(studentService).createProfile(request);
    }

    @Test
    void getProfileTest() {
        StudentResponse response = mock(StudentResponse.class);

        when(studentService.getProfile()).thenReturn(response);

        assertEquals(response, studentController.getProfile());
        verify(studentService).getProfile();
    }

    @Test
    void updateProfileTest() {
        UpdateStudentRequest request = mock(UpdateStudentRequest.class);
        StudentResponse response = mock(StudentResponse.class);

        when(studentService.updateProfile(request)).thenReturn(response);

        assertEquals(response, studentController.updateProfile(request));
        verify(studentService).updateProfile(request);
    }

    @Test
    void uploadProfileImageTest() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "profile.png", "image/png", new byte[]{1, 2, 3}
        );
        StudentResponse response = mock(StudentResponse.class);

        when(studentService.uploadProfileImage(file)).thenReturn(response);

        assertEquals(response, studentController.uploadProfileImage(file));
        verify(studentService).uploadProfileImage(file);
    }

    @Test
    void uploadResumeTest() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", new byte[]{1, 2, 3}
        );
        StudentResponse response = mock(StudentResponse.class);

        when(studentService.uploadResume(file)).thenReturn(response);

        assertEquals(response, studentController.uploadResume(file));
        verify(studentService).uploadResume(file);
    }

    @Test
    void fetchResultsTest() {
        CollegeResultResponse response = mock(CollegeResultResponse.class);

        when(collegeResultService.fetchResults("23PA1A4203"))
                .thenReturn(response);

        assertEquals(response,
                studentController.fetchResults("23PA1A4203"));

        verify(collegeResultService).fetchResults("23PA1A4203");
    }
}
