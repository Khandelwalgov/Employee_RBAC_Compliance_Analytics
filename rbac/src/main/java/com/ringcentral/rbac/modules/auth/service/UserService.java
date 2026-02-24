package com.ringcentral.rbac.modules.auth.service;

import com.ringcentral.rbac.modules.auth.dto.UserDto;
import com.ringcentral.rbac.modules.auth.entity.Roles;
import com.ringcentral.rbac.modules.auth.entity.Users;
import com.ringcentral.rbac.modules.auth.repository.RoleRepository;
import com.ringcentral.rbac.modules.auth.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository theUserRepository, RoleRepository theRoleRepository, PasswordEncoder thePasswordEncoder){
        userRepository=theUserRepository;
        roleRepository=theRoleRepository;
        passwordEncoder=thePasswordEncoder;
    }


    @Transactional
    public Users saveUser(UserDto userDto){
        Users user = new Users();
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setUsername(userDto.getUsername());
        user.setIsEnabled(userDto.getIsEnabled());
        if (userDto.getRoles() != null) {
            Set<Roles> roles = userDto.getRoles().stream()
                    .map(roleName -> roleRepository.findByName(roleName)
                            .orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }

        return userRepository.save(user);
    }
}
