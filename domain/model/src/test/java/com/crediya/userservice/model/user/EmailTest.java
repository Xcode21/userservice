package com.crediya.userservice.model.user;

import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class EmailTest {

    @Test
    void shouldCreateValidEmailWhenFormatIsCorrect() {
        Email email = new Email("juan@example.com");
        assertThat(email.getValue()).isEqualTo("juan@example.com");
    }

    @Test
    void shouldNormalizeEmailToLowercase() {
        Email email = new Email("JUAN@EXAMPLE.COM");
        assertThat(email.getValue()).isEqualTo("juan@example.com");
    }

    @Test
    void shouldTrimWhitespaceFromEmail() {
        Email email = new Email("  juan@example.com  ");
        assertThat(email.getValue()).isEqualTo("juan@example.com");
    }

    @Test
    void shouldAcceptValidEmailFormats() {
        String[] validEmails = {
            "test@example.com",
            "user.name@domain.co",
            "user+tag@example.org",
            "firstname.lastname@company.com",
            "test123@test-domain.com",
            "a@b.co"
        };

        for (String validEmail : validEmails) {
            assertThatCode(() -> new Email(validEmail))
                .describedAs("Email should be valid: " + validEmail)
                .doesNotThrowAnyException();
        }
    }

    @Test
    void shouldFailWhenEmailIsNull() {
        assertThatThrownBy(() -> new Email(null))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Invalid user data provided: Email cannot be null or empty");
    }

    @Test
    void shouldFailWhenEmailIsEmpty() {
        assertThatThrownBy(() -> new Email(""))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Invalid user data provided: Email cannot be null or empty");
    }

    @Test
    void shouldFailWhenEmailIsWhitespace() {
        assertThatThrownBy(() -> new Email("   "))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Invalid user data provided: Email cannot be null or empty");
    }

    @Test
    void shouldFailWhenEmailFormatIsInvalid() {
        String[] invalidEmails = {
            "invalid-email",
            "@example.com",
            "user@",
            "user@@example.com",
            "user@example",
            "user.example.com",
            "user @example.com",
            "user@ex ample.com"
        };

        for (String invalidEmail : invalidEmails) {
            assertThatThrownBy(() -> new Email(invalidEmail))
                .describedAs("Email should be invalid: " + invalidEmail)
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Invalid email format");
        }
    }

    @Test
    void shouldReturnEmailValueInToString() {
        Email email = new Email("test@example.com");
        assertThat(email.toString()).isEqualTo("test@example.com");
    }

    @Test
    void shouldImplementEqualsCorrectly() {
        Email email1 = new Email("test@example.com");
        Email email2 = new Email("TEST@EXAMPLE.COM"); // Se normaliza
        Email email3 = new Email("different@example.com");

        assertThat(email1).isEqualTo(email2); // Normalizados son iguales
        assertThat(email1).isNotEqualTo(email3);
    }

    @Test
    void shouldImplementHashCodeCorrectly() {
        Email email1 = new Email("test@example.com");
        Email email2 = new Email("TEST@EXAMPLE.COM"); // Se normaliza
        
        assertThat(email1.hashCode()).isEqualTo(email2.hashCode());
    }
}