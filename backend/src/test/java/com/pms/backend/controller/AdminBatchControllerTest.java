package com.pms.backend.controller;

import com.pms.backend.dto.response.StudentResponse;
import com.pms.backend.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBatchControllerTest {

    @Mock
    private StudentService studentService;

    @InjectMocks
    private AdminBatchController controller;

    @Test
    void getStudentsByBatchTest() {
        List<StudentResponse> students =
                List.of(mock(StudentResponse.class));

        when(studentService.getStudentsByGraduationYear(2026))
                .thenReturn(students);

        assertEquals(students, controller.getStudentsByBatch(2026));
    }

    @Test
    void getAvailableBatchesTest() {
        List<Integer> batches = List.of(2025, 2026);

        when(studentService.getAvailableBatches()).thenReturn(batches);

        assertEquals(batches, controller.getAvailableBatches());
    }
}