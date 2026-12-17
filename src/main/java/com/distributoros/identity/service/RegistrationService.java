package com.distributoros.identity.service;

import com.distributoros.business.entity.Business;
import com.distributoros.business.repository.BusinessRepository;
import com.distributoros.identity.api.RegisterRequest;
import com.distributoros.identity.api.RegisterResponse;
import com.distributoros.identity.entity.BusinessMembership;
import com.distributoros.identity.entity.BusinessMembershipRole;
import com.distributoros.identity.entity.User;
import com.distributoros.identity.repository.BusinessMembershipRepository;
import com.distributoros.identity.repository.UserRepository;
import java.util.Objects;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
  private final BusinessRepository businesses;
  private final UserRepository users;
  private final BusinessMembershipRepository memberships;
  private final PasswordEncoder passwordEncoder;

  public RegistrationService(
      BusinessRepository businesses,
      UserRepository users,
      BusinessMembershipRepository memberships,
      PasswordEncoder passwordEncoder) {
    this.businesses = businesses;
    this.users = users;
    this.memberships = memberships;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public RegisterResponse register(RegisterRequest request) {
    String email = User.normalizeEmail(request.email());
    if (users.findByEmail(email).isPresent()) {
      throw new DuplicateEmailException();
    }

    Business business = businesses.save(new Business(request.businessName().strip()));
    User user =
        User.create(
            request.ownerName().strip(),
            email,
            Objects.requireNonNull(
                passwordEncoder.encode(Objects.requireNonNull(request.password(), "password")),
                "password encoder returned null"));
    try {
      user = users.saveAndFlush(user);
    } catch (DataIntegrityViolationException ex) {
      if (isEmailConflict(ex)) {
        throw new DuplicateEmailException();
      }
      throw ex;
    }
    BusinessMembership membership =
        memberships.save(BusinessMembership.create(user, business, BusinessMembershipRole.OWNER));
    return new RegisterResponse(business.getId(), user.getId(), membership.getId());
  }

  private boolean isEmailConflict(Throwable error) {
    for (Throwable cause = error; cause != null; cause = cause.getCause()) {
      if (cause instanceof ConstraintViolationException violation
          && "uq_users_email".equals(violation.getConstraintName())) {
        return true;
      }
    }
    return false;
  }
}
