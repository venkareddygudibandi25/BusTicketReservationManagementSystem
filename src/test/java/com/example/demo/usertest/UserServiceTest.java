package com.example.demo.usertest;

import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.email.EmailService;
import com.example.demo.repo.RoleRepo;
import com.example.demo.repo.UserRepo;

public class UserServiceTest {
	@Mock
	private UserRepo userRepo;
	@Mock
	private RoleRepo roleRepo;
	@Mock
	private PasswordEncoder passwordEncoder;
	@Mock
	private EmailService emailService;

}
