package com.example.demo.user.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.APIResponse;
import com.example.demo.dto.PasswordChangeRequest;
import com.example.demo.dto.UserDto;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.email.EmailService;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.CustomException;
import com.example.demo.exception.ExceptionMessages;
import com.example.demo.password.PasswordGenerator;
import com.example.demo.repo.RoleRepo;
import com.example.demo.repo.UserRepo;
import com.example.demo.validation.ValidationService;

import jakarta.mail.MessagingException;
@Service
public class UserService {
	
	private final UserRepo userRepository;


	private final RoleRepo roleRepo;

	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	

	public UserService(UserRepo userRepository,  RoleRepo roleRepo,
			PasswordEncoder passwordEncoder, EmailService emailService) {
		this.userRepository = userRepository;
		this.roleRepo = roleRepo;
		this.passwordEncoder = passwordEncoder;
		this.emailService = emailService;
	}
    APIResponse response = new APIResponse();



	public ResponseEntity<APIResponse> createUser(@RequestBody UserDto dto) {

	    if (userRepository.existsByEmail(dto.getEmail())) {
	        throw new CustomException("Email already exists: " + dto.getEmail());
	    }

	    Role role = roleRepo.findById(dto.getRole())
	            .orElseThrow(() -> new CustomException(ExceptionMessages.INVALID_USER_ROLE + dto.getRole()));

	    User user = new User();
	    ValidationService.validateUser(dto);
	    BeanUtils.copyProperties(dto, user);

	    String randomPassword = PasswordGenerator.generateRandomPassword();
	    user.setPassword(passwordEncoder.encode(randomPassword));
	    user.setRole(role);

	    userRepository.save(user);

	    try {
	        emailService.sendWelcomeEmail(user.getEmail(), user.getName(), randomPassword);
	    } catch (MessagingException e) {
	        throw new CustomException("Failed to send welcome email: " + e.getMessage());
	    }

	    response.setStatusCode(HttpStatus.OK.value());
	    response.setIsError(false);
	    response.setResult("User created successfully");

	    return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	 
	    public ResponseEntity<APIResponse> getUserById(Long id) {
	        User user = userRepository.findById(id)
	                .orElseThrow(() -> new CustomException(ExceptionMessages.USER_NOT_FOUND + id));

	        UserResponseDto dto = new UserResponseDto();
	        BeanUtils.copyProperties(user, dto);
	        dto.setRoleName(user.getRole().getName());

	        response.setStatusCode(HttpStatus.OK.value());
	        response.setIsError(false);
	        response.setResult(dto);

	        return new ResponseEntity<>(response,HttpStatus.OK);
	    }


	    
	    public ResponseEntity<APIResponse> getAllUsers() {
	            List<UserResponseDto> users = userRepository.findAll()
	                    .stream()
	                    .map(a -> {
	                        UserResponseDto dto = new UserResponseDto();
	                        BeanUtils.copyProperties(a, dto);
	                        dto.setRoleName(a.getRole().getName());
	                        return dto;
	                    })
	                    .collect(Collectors.toList());

	            response.setStatusCode(HttpStatus.OK.value());
	            response.setIsError(false);
	            response.setResult(users);

		        return new ResponseEntity<>(response,HttpStatus.OK);

	        
	    }

	    
	    public ResponseEntity<APIResponse> updateUser(Long id, UserDto userDto) {
	    	if (userRepository.existsByEmail(userDto.getEmail())) {
		        throw new CustomException("Email already exists: " + userDto.getEmail());
		    }
	    	
	            User user = userRepository.findById(id)
	                    .orElseThrow(() -> new CustomException(ExceptionMessages.USER_NOT_FOUND + id));
	            if (userRepository.existsByEmail(userDto.getEmail())) {
	    	        throw new CustomException("Email already exists: " + userDto.getEmail());
	    	    }

	            ValidationService.validateUser(userDto);

	            BeanUtils.copyProperties(userDto, user);
	            userRepository.save(user);

	            response.setStatusCode(HttpStatus.OK.value());
	            response.setIsError(false);
	            response.setResult("User updated successfully!");

		        return new ResponseEntity<>(response,HttpStatus.CREATED);

	       
	    }

	    
	    public ResponseEntity<APIResponse> deleteUser(Long id) {
	        
	            User user = userRepository.findById(id)
	                    .orElseThrow(() -> new CustomException(ExceptionMessages.USER_NOT_FOUND + id));

	            userRepository.delete(user);

	            APIResponse response = new APIResponse();
	            response.setStatusCode(HttpStatus.OK.value());
	            response.setIsError(false);
	            response.setResult("User deleted successfully with ID: " + id);

		        return new ResponseEntity<>(response,HttpStatus.OK);

	       
	    }

	   

	    
	   

	    
	    public UserResponseDto findByEmail(String email) {
	            User user = userRepository.findByEmail(email);

	            UserResponseDto dto=new UserResponseDto();
	            BeanUtils.copyProperties(user, dto);
	            dto.setRoleName(user.getRole().getName());

	            return dto;

	        
	    }
	    public ResponseEntity<APIResponse> changePassword(PasswordChangeRequest request) {
	            User user = userRepository.findById(request.getUserId())
	                    .orElseThrow(() -> new CustomException(ExceptionMessages.USER_NOT_FOUND + request.getUserId()));

	            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
	                throw new CustomException(ExceptionMessages.OLD_PASSWORD_INCORRECT);
	            }

	            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
	            userRepository.save(user);

	            APIResponse response = new APIResponse();
	            response.setStatusCode(HttpStatus.OK.value());
	            response.setIsError(false);
	            response.setResult("Password changed successfully!");

	            return ResponseEntity.ok(response);
	    }


	}
