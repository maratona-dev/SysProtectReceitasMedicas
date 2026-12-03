package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sysprotect.receitasmedicas.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByUsername(String username);

    @EntityGraph(attributePaths = {"roles", "unidadesGestoras"})
    Optional<AppUser> findComDetalhesByUsername(String username);

    boolean existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
            String username,
            UUID unidadeGestoraId
    );
}
