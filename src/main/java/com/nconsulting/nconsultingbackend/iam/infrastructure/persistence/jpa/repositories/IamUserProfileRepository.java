package com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories;

import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IamUserProfileRepository extends JpaRepository<IamUserProfile, Long> {

    Optional<IamUserProfile> findByUser_Id(Long userId);
}
