package com.ringcentral.rbac.modules.auth.dto;

import lombok.Data;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class UserResponseDto {
    private Long id;
    private String username;
    private Boolean isEnabled;
    private Set<String> roles;


    public static UserResponseDto fromEntity(com.ringcentral.rbac.modules.auth.entity.Users user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setIsEnabled(user.getIsEnabled());
        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                    .map(role -> role.getName())
                    .collect(Collectors.toSet()));
        }

        return dto;
    }
}