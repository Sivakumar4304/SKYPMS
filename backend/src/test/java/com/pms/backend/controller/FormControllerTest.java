package com.pms.backend.controller;

import com.pms.backend.dto.request.FormRequestDto;
import com.pms.backend.dto.request.SubmitFormRequestDto;
import com.pms.backend.dto.response.FormResponseDto;
import com.pms.backend.service.FormService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FormControllerTest {

    @Mock
    private FormService formService;

    @InjectMocks
    private FormController controller;

    @Test
    void createFormTest() {
        FormRequestDto request = mock(FormRequestDto.class);
        FormResponseDto response = mock(FormResponseDto.class);

        when(formService.createForm(request)).thenReturn(response);

        ResponseEntity<FormResponseDto> result = controller.createForm(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void submitFormTest() {
        SubmitFormRequestDto request = mock(SubmitFormRequestDto.class);

        ResponseEntity<String> result = controller.submitForm(1L, request);

        verify(formService).submitForm(1L, request);
        assertEquals("Form submitted successfully", result.getBody());
    }

    @Test
    void getFormTest() {
        FormResponseDto response = mock(FormResponseDto.class);

        when(formService.getFormById(1L)).thenReturn(response);

        ResponseEntity<FormResponseDto> result = controller.getForm(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void getFormsByDriveTest() {
        List<FormResponseDto> response =
                List.of(mock(FormResponseDto.class));

        when(formService.getFormsByDrive(1L)).thenReturn(response);

        ResponseEntity<?> result = controller.getFormsByDrive(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void updateFormTest() {
        FormRequestDto request = mock(FormRequestDto.class);
        FormResponseDto response = mock(FormResponseDto.class);

        when(formService.updateForm(1L, request)).thenReturn(response);

        ResponseEntity<FormResponseDto> result =
                controller.updateForm(1L, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void publishFormTest() {
        ResponseEntity<String> result = controller.publishForm(1L);

        verify(formService).publishForm(1L);
        assertEquals("Form published successfully", result.getBody());
    }

    @Test
    void closeFormTest() {
        ResponseEntity<String> result = controller.closeForm(1L);

        verify(formService).closeForm(1L);
        assertEquals("Form closed successfully", result.getBody());
    }

    @Test
    void deleteFormTest() {
        ResponseEntity<String> result = controller.deleteForm(1L);

        verify(formService).deleteForm(1L);
        assertEquals("Form deleted successfully", result.getBody());
    }
}