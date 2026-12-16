package com.distributoros.identity.repository;

import com.distributoros.identity.entity.BusinessMembership;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessMembershipRepository extends JpaRepository<BusinessMembership, UUID> {
  Optional<BusinessMembership> findByUserIdAndBusinessId(UUID userId, UUID businessId);
}
