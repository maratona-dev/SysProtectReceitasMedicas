package com.sysprotect.receitasmedicas.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sysprotect.receitasmedicas.model.Medico;

public interface MedicoRepository
        extends JpaRepository<Medico, UUID>,
                JpaSpecificationExecutor<Medico> {

    boolean existsByCrmAndUfCrm(String crm, String ufCrm);

    boolean existsByCrmAndUfCrmAndIdNot(String crm, String ufCrm, UUID id);

    Optional<Medico> findByCrmAndUfCrm(String crm, String ufCrm);
}
