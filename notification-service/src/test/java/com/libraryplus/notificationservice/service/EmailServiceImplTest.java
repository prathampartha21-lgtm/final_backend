package com.libraryplus.notificationservice.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.libraryplus.notificationservice.service.EmailServiceImpl;

class EmailServiceImplTest {

    @Test
    void testSendEmailSuccess() {

        JavaMailSender mailSender = mock(JavaMailSender.class);

        EmailServiceImpl emailService =
                new EmailServiceImpl(mailSender, "test@mail.com");

        assertDoesNotThrow(() ->
                emailService.sendEmail(
                        "user@mail.com",
                        "Test Subject",
                        "Test Body"
                )
        );

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void testSendEmailFailure() {

        JavaMailSender mailSender = mock(JavaMailSender.class);

        doThrow(new MailException("SMTP error") {})
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        EmailServiceImpl emailService =
                new EmailServiceImpl(mailSender, "test@mail.com");

        assertThrows(RuntimeException.class, () ->
                emailService.sendEmail(
                        "user@mail.com",
                        "Test Subject",
                        "Test Body"
                )
        );
    }
}