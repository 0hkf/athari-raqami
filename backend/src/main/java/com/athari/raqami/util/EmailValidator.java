package com.athari.raqami.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class EmailValidator {

    private final Pattern pattern;

    public EmailValidator(@Value("${app.email.allowed-domain-pattern}") String patternStr) {
        this.pattern = Pattern.compile(patternStr);
    }

    public boolean isValid(String email) {
        if (email == null || email.isBlank())
            return false;
        return pattern.matcher(email.trim().toLowerCase()).matches();
    }
}
