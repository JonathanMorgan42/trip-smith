package at.ac.tuwien.sepr.groupphase.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

class PasswordDictionary implements ConstraintValidator<Password, String>  {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final String DICTIONARY_URL = "https://objects.githubusercontent.com/github-production-release-asset-2e65be/97553311/d4f580f8-6b49-11e7-8f70-7f460f85ab3a?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=releaseassetproduction%2F20250505%2Fus-east-1%2Fs3%2Faws4_request&X-Amz-Date=20250505T083904Z&X-Amz-Expires=300&X-Amz-Signature=5538b8be8603c6edf7a98c53fc100115efefaab871fcfab5e2f87f9eab51dbf8&X-Amz-SignedHeaders=host&response-content-disposition=attachment%3B%20filename%3Drockyou.txt&response-content-type=application%2Foctet-stream";
    private static final String EXPECTED_CHECKSUM = "6359fe9a1fee8b593072489d9c6a54fc4df05bbe268a8c68e4ca97a222dc3d3173b2440417360ad205f8358466c85a1b1db75bd1ae284232117cbb7edb8e7acd";
    private static final Set<String> COMMON_PASSWORDS;

    private static boolean matchChecksum(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] hash = digest.digest(content);
            String checksum = Arrays.stream(ArrayUtils.toObject(hash))
                .map("%02X"::formatted)
                .collect(Collectors.joining());
            return EXPECTED_CHECKSUM.equals(checksum);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-512 algorithm not found", e);
        }
    }

    private static byte[] downloadFile() {
        try (var in = URI.create(DICTIONARY_URL).toURL().openStream(); var out = new ByteArrayOutputStream()) {
            in.transferTo(out);
            return out.toByteArray();
        } catch (MalformedURLException e) {
            LOGGER.error("Invalid dictionary URL", e);
            throw new RuntimeException(e);
        } catch (IOException e) {
            LOGGER.error("Failed to download dictionary file", e);
            throw new RuntimeException(e);
        }
    }

    static {
        byte[] content = downloadFile();
        if (!matchChecksum(content)) {
            LOGGER.error("Password dictionary checksum mismatch");
            throw new RuntimeException("Password dictionary checksum mismatch");
        }

        COMMON_PASSWORDS = Arrays.stream(new String(content, StandardCharsets.UTF_8).split("\n"))
            .map(String::trim)
            .map(String::toLowerCase)
            .collect(Collectors.toSet());
    }

    @Override
    public void initialize(Password constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext constraintValidatorContext) {
        return password == null || !COMMON_PASSWORDS.contains(password.trim().toLowerCase());
    }
}
