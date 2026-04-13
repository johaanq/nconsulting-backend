package com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories;

import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);
}
