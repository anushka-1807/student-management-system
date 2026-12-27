package com.cwm.studentmanagement.service.impl;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cwm.studentmanagement.model.Role;
import com.cwm.studentmanagement.model.Users;
import com.cwm.studentmanagement.repository.UsersRepository;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Service
public class UserServiceImpl implements UserDetailsService {
	
	private final UsersRepository usersRepository;
	
	public UserServiceImpl(UsersRepository usersRepository) {
		this.usersRepository = usersRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Users users = usersRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Invalid username"));

		Role role = users.getRole() != null ? users.getRole() : Role.ADMIN;

		return User.withUsername(users.getUsername())
				.password(users.getPassword())
				.roles(role.name())
				.disabled(!users.isActive())
				.build();
	}
	
}
