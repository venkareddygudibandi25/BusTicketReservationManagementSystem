package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.UserToken;

public interface UserTokenRepo extends JpaRepository<UserToken, Long>{
	public void deleteByUserId(Long id);

}
