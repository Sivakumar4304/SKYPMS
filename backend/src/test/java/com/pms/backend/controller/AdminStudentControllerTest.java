package com.pms.backend.controller;

import com.pms.backend.dto.response.AdminStudentResponse;
import com.pms.backend.enums.Branch;
import com.pms.backend.service.AdminStudentService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminStudentControllerTest {

    @Mock
    private AdminStudentService adminStudentService;

    @InjectMocks
    private AdminStudentController controller;

    @Test
    void getStudentsTest() {
        Page<AdminStudentResponse> page =
                new PageImpl<>(List.of(mock(AdminStudentResponse.class)));

        when(adminStudentService.getStudents(
                null, null, null, null, null, null, null,
                0, 10, "id", "asc"
        )).thenReturn(page);

        Page<AdminStudentResponse> result = controller.getStudents(
                null, null, null, null, null, null, null,
                0, 10, "id", "asc"
        );

        assertEquals(page, result);
    }

    @Test
    void getStudentByIdTest() {
        AdminStudentResponse response = mock(AdminStudentResponse.class);

        when(adminStudentService.getStudentById(1L)).thenReturn(response);

        assertEquals(response, controller.getStudentById(1L));
    }

    @Test
    void deleteStudentTest() {
        controller.deleteStudent(1L);

        verify(adminStudentService).deleteStudent(1L);
    }
}