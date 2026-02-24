package com.ringcentral.rbac.modules.auth.dto;

import lombok.Data;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class UserDto {
    private Long id;
    private String username;
    private Boolean isEnabled;
    private Instant createdAt;
    private Instant updatedAt;
    private Set<String> roles;
    private String password;

    public static UserDto fromEntity(com.ringcentral.rbac.modules.auth.entity.Users user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setIsEnabled(user.getIsEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setPassword(user.getPassword());

        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                    .map(role -> role.getName())
                    .collect(Collectors.toSet()));
        }

        return dto;
    }
}