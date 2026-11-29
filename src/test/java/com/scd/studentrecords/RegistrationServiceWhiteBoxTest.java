package com.scd.studentrecords;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Task 2: Basic White-Box Testing (Basis Path Testing)
 * Target Method: RegistrationService.register(String username, String password, String confirmPassword)
 * Cyclomatic Complexity V(G) = 13 -> 13 Independent Execution Paths (WB-TC-01 to WB-TC-13)
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RegistrationServiceWhiteBoxTest {

    private StubUserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private RegistrationService registrationService;

    static class StubUserRepository extends UserRepository {
        boolean existsResult = false;
        boolean throwDuplicateOnInsert = false;
        boolean registerCalled = false;
        String savedUsername;
        String savedEncodedPassword;

        StubUserRepository() {
            super(null);
        }

        @Override
        public boolean existsByUsername(String username) {
            return existsResult;
        }

        @Override
        public void registerUser(String username, String encodedPassword) {
            if (throwDuplicateOnInsert) {
                throw new DuplicateKeyException("Duplicate entry for key 'users.username'");
            }
            this.registerCalled = true;
            this.savedUsername = username;
            this.savedEncodedPassword = encodedPassword;
        }
    }

    @BeforeEach
    void setUp() {
        userRepository = new StubUserRepository();
        passwordEncoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "ENC(" + rawPassword + ")";
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return ("ENC(" + rawPassword + ")").equals(encodedPassword);
            }
        };
        registrationService = new RegistrationService(userRepository, passwordEncoder);
    }

    @Test
    @Order(1)
    @DisplayName("WB-TC-01 | Path P1: username == null -> IllegalArgumentException('Username is required.')")
    void testPath01_NullUsername() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register(null, "ValidPass1", "ValidPass1")
        );
        assertEquals("Username is required.", ex.getMessage());
    }

    @Test
    @Order(2)
    @DisplayName("WB-TC-02 | Path P2: username.isBlank() -> IllegalArgumentException('Username is required.')")
    void testPath02_BlankUsername() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("   ", "ValidPass1", "ValidPass1")
        );
        assertEquals("Username is required.", ex.getMessage());
    }

    @Test
    @Order(3)
    @DisplayName("WB-TC-03 | Path P3: Invalid username regex -> IllegalArgumentException('Username must contain 3-30...')")
    void testPath03_InvalidUsernameFormat() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("ab", "ValidPass1", "ValidPass1")
        );
        assertEquals("Username must contain 3-30 letters, numbers or underscores.", ex.getMessage());
    }

    @Test
    @Order(4)
    @DisplayName("WB-TC-04 | Path P4: password == null -> IllegalArgumentException('Password must contain at least 8...')")
    void testPath04_NullPassword() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", null, null)
        );
        assertEquals("Password must contain at least 8 characters.", ex.getMessage());
    }

    @Test
    @Order(5)
    @DisplayName("WB-TC-05 | Path P5: password.length() < 8 -> IllegalArgumentException('Password must contain at least 8...')")
    void testPath05_ShortPassword() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "Abc1234", "Abc1234")
        );
        assertEquals("Password must contain at least 8 characters.", ex.getMessage());
    }

    @Test
    @Order(6)
    @DisplayName("WB-TC-06 | Path P6: password UTF-8 bytes > 72 -> IllegalArgumentException('Password is too long.')")
    void testPath06_TooLongPassword() {
        String longPass = "Aa1" + "x".repeat(70); // 73 bytes (> 72)
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", longPass, longPass)
        );
        assertEquals("Password is too long.", ex.getMessage());
    }

    @Test
    @Order(7)
    @DisplayName("WB-TC-07 | Path P7: Missing uppercase -> IllegalArgumentException('Password must contain uppercase...')")
    void testPath07_PasswordMissingUppercase() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "validpass1", "validpass1")
        );
        assertEquals("Password must contain uppercase, lowercase and numeric characters.", ex.getMessage());
    }

    @Test
    @Order(8)
    @DisplayName("WB-TC-08 | Path P8: Missing lowercase -> IllegalArgumentException('Password must contain uppercase...')")
    void testPath08_PasswordMissingLowercase() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "VALIDPASS1", "VALIDPASS1")
        );
        assertEquals("Password must contain uppercase, lowercase and numeric characters.", ex.getMessage());
    }

    @Test
    @Order(9)
    @DisplayName("WB-TC-09 | Path P9: Missing numeric digit -> IllegalArgumentException('Password must contain uppercase...')")
    void testPath09_PasswordMissingDigit() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "ValidPassOnly", "ValidPassOnly")
        );
        assertEquals("Password must contain uppercase, lowercase and numeric characters.", ex.getMessage());
    }

    @Test
    @Order(10)
    @DisplayName("WB-TC-10 | Path P10: confirmPassword mismatch -> IllegalArgumentException('Passwords do not match.')")
    void testPath10_ConfirmPasswordMismatch() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "ValidPass1", "Different1")
        );
        assertEquals("Passwords do not match.", ex.getMessage());
    }

    @Test
    @Order(11)
    @DisplayName("WB-TC-11 | Path P11: existsByUsername == true -> IllegalArgumentException('Username already exists.')")
    void testPath11_UsernameAlreadyExistsPreCheck() {
        userRepository.existsResult = true;
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "ValidPass1", "ValidPass1")
        );
        assertEquals("Username already exists.", ex.getMessage());
    }

    @Test
    @Order(12)
    @DisplayName("WB-TC-12 | Path P12: DuplicateKeyException on insert -> IllegalArgumentException('Username already exists.')")
    void testPath12_DuplicateKeyExceptionOnInsert() {
        userRepository.existsResult = false;
        userRepository.throwDuplicateOnInsert = true;
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> registrationService.register("atiq_01", "ValidPass1", "ValidPass1")
        );
        assertEquals("Username already exists.", ex.getMessage());
    }

    @Test
    @Order(13)
    @DisplayName("WB-TC-13 | Path P13: All validations pass -> User encoded and registered successfully")
    void testPath13_SuccessfulRegistration() {
        userRepository.existsResult = false;
        userRepository.throwDuplicateOnInsert = false;

        assertDoesNotThrow(() ->
            registrationService.register("  atiq_01  ", "ValidPass1", "ValidPass1")
        );
        assertTrue(userRepository.registerCalled);
        assertEquals("atiq_01", userRepository.savedUsername);
        assertEquals("ENC(ValidPass1)", userRepository.savedEncodedPassword);
    }
}
