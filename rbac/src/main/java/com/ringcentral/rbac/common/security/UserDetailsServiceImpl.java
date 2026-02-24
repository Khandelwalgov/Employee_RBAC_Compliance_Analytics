package com.ringcentral.rbac.common.security;

import com.ringcentral.rbac.modules.auth.entity.Users;
import com.ringcentral.rbac.modules.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private UserRepository userRepository;

    @Autowired
    public UserDetailsServiceImpl(UserRepository theUserRepository){
        userRepository=theUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username){
        Users user = userRepository.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("Username not found "+ username));

        return new User(user.getUsername(),user.getPassword(),user.getIsEnabled(),true,true,true,user.getRoles().stream().map(role->new SimpleGrantedAuthority(role.getName())).collect(Collectors.toList()));
    }
}
