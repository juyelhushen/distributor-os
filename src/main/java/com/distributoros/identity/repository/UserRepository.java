package com.distributoros.identity.repository;

import com.distributoros.identity.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

  Optional<User> findByBusinessIdAndEmail(UUID businessId, String email);
}
