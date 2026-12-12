
package com.pms.backend.controller;

import com.pms.backend.dto.request.*;
import com.pms.backend.dto.response.AuthenticationResponse;
import com.pms.backend.service.AuthenticationService;
import com.pms.backend.service.OtpService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private OtpService otpService;

    @InjectMocks
    private AuthenticationController authenticationController;

    @Test
    void sendOtpTest() {
        String result = authenticationController.sendOtp("test@college.edu");

        verify(otpService).generateOtp("test@college.edu");
        assertEquals("OTP Sent Successfully", result);
    }

    @Test
    void registerTest() {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email("siva@college.edu")
                .password("password123")
                .otp("123456")
                .build();

        AuthenticationResponse response = AuthenticationResponse.builder()
                .message("Registration successful")
                .token("test-token")
                .email("siva@college.edu")
                .build();

        when(authenticationService.register(request)).thenReturn(response);

        AuthenticationResponse result =
                authenticationController.register(request);

        assertEquals(response, result);
        verify(authenticationService).register(request);
    }

    @Test
    void loginTest() {
        LoginRequest request = LoginRequest.builder()
                .email("siva@college.edu")
                .password("password123")
                .build();

        AuthenticationResponse response = AuthenticationResponse.builder()
                .message("Login successful")
                .token("test-token")
                .email("siva@college.edu")
                .build();

        when(authenticationService.login(request)).thenReturn(response);

        AuthenticationResponse result =
                authenticationController.login(request);

        assertEquals(response, result);
        verify(authenticationService).login(request);
    }

    @Test
    void resetPasswordTest() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("siva@college.edu");
        request.setOtp("123456");
        request.setNewPassword("newpassword123");

        String result = authenticationController.resetPassword(request);

        verify(authenticationService).resetPassword(
                "siva@college.edu",
                "123456",
                "newpassword123"
        );

        assertEquals("Password reset successfully", result);
    }
}
