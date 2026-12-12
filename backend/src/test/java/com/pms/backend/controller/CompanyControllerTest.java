package com.pms.backend.controller;

import com.pms.backend.dto.request.CompanyRequest;
import com.pms.backend.dto.response.CompanyResponse;
import com.pms.backend.service.CompanyService;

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
class CompanyControllerTest {

    @Mock
    private CompanyService companyService;

    @InjectMocks
    private CompanyController controller;

    @Test
    void createCompanyTest() {
        CompanyRequest request = mock(CompanyRequest.class);
        CompanyResponse response = mock(CompanyResponse.class);

        when(companyService.createCompany(request)).thenReturn(response);

        ResponseEntity<CompanyResponse> result = controller.createCompany(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void getAllCompaniesTest() {
        List<CompanyResponse> companies = List.of(mock(CompanyResponse.class));

        when(companyService.getAllCompanies()).thenReturn(companies);

        ResponseEntity<List<CompanyResponse>> result = controller.getAllCompanies();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(companies, result.getBody());
    }

    @Test
    void getCompanyByIdTest() {
        CompanyResponse response = mock(CompanyResponse.class);

        when(companyService.getCompanyById(1L)).thenReturn(response);

        ResponseEntity<CompanyResponse> result = controller.getCompanyById(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void updateCompanyTest() {
        CompanyRequest request = mock(CompanyRequest.class);
        CompanyResponse response = mock(CompanyResponse.class);

        when(companyService.updateCompany(1L, request)).thenReturn(response);

        ResponseEntity<CompanyResponse> result = controller.updateCompany(1L, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void deleteCompanyTest() {
        ResponseEntity<String> result = controller.deleteCompany(1L);

        verify(companyService).deleteCompany(1L);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Company deleted successfully.", result.getBody());
    }
}