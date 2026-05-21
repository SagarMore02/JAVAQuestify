package com.questify.repository;

import com.questify.entity.OrganizerOrganization;
import com.questify.entity.OrganizerOrganizationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrganizerOrganizationRepository extends JpaRepository<OrganizerOrganization, OrganizerOrganizationId> {
    Optional<OrganizerOrganization> findById_OrganizerId(Long organizerId);

    @Query("SELECT oo FROM OrganizerOrganization oo WHERE oo.id.organizationId = :orgId")
    List<OrganizerOrganization> findByOrganizationId(@Param("orgId") Long orgId);
}
