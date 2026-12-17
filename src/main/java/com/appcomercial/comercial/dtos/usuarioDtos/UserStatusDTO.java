package com.appcomercial.comercial.dtos.usuarioDtos;

import java.util.List;

public record UserStatusDTO(
        boolean isAuthenticated,
        String username,
        List<String> roles
) {
}