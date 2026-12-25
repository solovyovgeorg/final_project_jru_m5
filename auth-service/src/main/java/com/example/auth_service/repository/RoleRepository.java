package com.example.auth_service.repository;

import com.example.auth_service.model.Role;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleRepository extends CrudRepository <Role, Long>{
    Optional<Role> getByAuthority(String authority);
    Set<Role> findAll();
}
