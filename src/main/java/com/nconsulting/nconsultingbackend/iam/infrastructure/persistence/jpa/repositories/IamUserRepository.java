package com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories;

import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IamUserRepository extends JpaRepository<IamUser, Long> {

    Optional<IamUser> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT DISTINCT u FROM IamUser u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<IamUser> findByUsernameWithRoles(@Param("username") String username);

    /**
     * Lectura explícita de roles (evita colección vacía por estado de sesión/Hibernate con JOIN FETCH).
     */
    @Query(
            value = """
                    SELECT r.name FROM iam_roles r
                    INNER JOIN iam_user_roles ur ON r.id = ur.role_id
                    INNER JOIN iam_users u ON u.id = ur.user_id
                    WHERE u.username = :username
                    ORDER BY r.name
                    """,
            nativeQuery = true
    )
    List<String> findRoleNamesByUsername(@Param("username") String username);
}
