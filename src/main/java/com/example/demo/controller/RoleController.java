package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Role;
import com.example.demo.repo.RoleRepo;

@RestController
@RequestMapping("/roles")
public class RoleController {
	@Autowired
	private RoleRepo roleRepo;
	@PostMapping
	public void createrole(@RequestBody Role role) {
		roleRepo.save(role);
		
	}

}
