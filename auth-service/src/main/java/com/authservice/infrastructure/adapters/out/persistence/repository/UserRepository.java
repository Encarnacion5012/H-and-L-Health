package com.authservice.infrastructure.adapters.out.persistence.repository;

import com.authservice.aplication.dto.commands.PageQueryCommand;
import com.authservice.infrastructure.adapters.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    @EntityGraph(attributePaths = "roles")
    Optional<UserEntity> findByEmailAndActiveTrue(String email);

    Optional<UserEntity> findByAuthUserIdAndActiveFalse(UUID authUserId);
    Optional<UserEntity> findByAuthUserIdAndActiveTrue(UUID authUserId);

    @Query("select user.email from UserEntity user where user.authUserId = :authUserId")
    Optional<String> findEmailByAuthUserId(@Param("authUserId") UUID authUserId);

    Page<UserEntity> findAllByActiveTrue(Pageable pageable);

    Page<UserEntity> findAll(Pageable pageable);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
