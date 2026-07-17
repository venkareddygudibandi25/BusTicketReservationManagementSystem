package com.example.demo.validation;

import com.example.demo.dto.UserDto;
import com.example.demo.exception.CustomException;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
@Service
public class ValidationService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[6-9]\\d{9}$");

    public static void validateUser(UserDto userDto) {

        if (userDto.getName() == null || userDto.getName().isBlank()) {
            throw new CustomException("Name cannot be empty");
        }
        String cleanedName = userDto.getName().trim().replaceAll("\\s{2,}", " ");
        userDto.setName(cleanedName);

        if (userDto.getEmail() == null || !EMAIL_PATTERN.matcher(userDto.getEmail()).matches()) {
            throw new CustomException("Invalid email format");
        }

        if (userDto.getPhone() == null || !PHONE_PATTERN.matcher(userDto.getPhone()).matches()) {
            throw new CustomException("Phone number must start with 6/7/8/9 and be 10 digits");
        }
    }
}
