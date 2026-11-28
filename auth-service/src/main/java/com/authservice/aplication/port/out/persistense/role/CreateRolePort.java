package com.authservice.aplication.port.out.persistense.role;


import com.authservice.domain.model.Role;

public interface CreateRolePort {
    void create(Role role);
}
