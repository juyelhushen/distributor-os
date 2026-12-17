package com.distributoros.identity.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.distributoros.business.entity.Business;
import com.distributoros.business.repository.BusinessRepository;
import com.distributoros.identity.api.RegisterRequest;
import com.distributoros.identity.entity.BusinessMembership;
import com.distributoros.identity.entity.BusinessMembershipRole;
import com.distributoros.identity.entity.MembershipStatus;
import com.distributoros.identity.entity.User;
import com.distributoros.identity.repository.BusinessMembershipRepository;
import com.distributoros.identity.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class RegistrationServiceTest {
  private final BusinessRepository businesses = mock(BusinessRepository.class);
  private final UserRepository users = mock(UserRepository.class);
  private final BusinessMembershipRepository memberships = mock(BusinessMembershipRepository.class);
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
  private final RegistrationService service =
      new RegistrationService(businesses, users, memberships, encoder);
  private final RegisterRequest request =
      new RegisterRequest(" Business ", " Owner ", "OWNER@EXAMPLE.COM", "password");

  @Test
  void createsBusinessUserAndOwnerMembership() {
    when(users.findByEmail("owner@example.com")).thenReturn(Optional.empty());
    when(businesses.save(any()))
        .thenAnswer(
            invocation -> {
              Business business = invocation.getArgument(0);
              business.setId(UUID.randomUUID());
              return business;
            });
    when(users.saveAndFlush(any()))
        .thenAnswer(
            invocation -> {
              User user = invocation.getArgument(0);
              user.setId(UUID.randomUUID());
              return user;
            });
    when(memberships.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    var response = service.register(request);
    assertThat(response.userId()).isNotNull();
    assertThat(response.businessId()).isNotNull();
    ArgumentCaptor<User> user = ArgumentCaptor.forClass(User.class);
    verify(users).saveAndFlush(user.capture());
    assertThat(user.getValue().getEmail()).isEqualTo("owner@example.com");
    assertThat(encoder.matches("password", user.getValue().getPasswordHash())).isTrue();
    ArgumentCaptor<BusinessMembership> membership =
        ArgumentCaptor.forClass(BusinessMembership.class);
    verify(memberships).save(membership.capture());
    assertThat(membership.getValue().getRole()).isEqualTo(BusinessMembershipRole.OWNER);
    assertThat(membership.getValue().getStatus()).isEqualTo(MembershipStatus.ACTIVE);
  }

  @Test
  void rejectsExistingEmailBeforeWrites() {
    when(users.findByEmail("owner@example.com"))
        .thenReturn(Optional.of(User.create("Other", "owner@example.com", "hash")));
    assertThatThrownBy(() -> service.register(request)).isInstanceOf(DuplicateEmailException.class);
    verify(businesses, never()).save(any());
  }

  @Test
  void translatesOnlyEmailUniqueConstraintRaces() {
    when(businesses.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    ConstraintViolationException constraint = mock(ConstraintViolationException.class);
    when(constraint.getConstraintName()).thenReturn("uq_users_email");
    when(users.saveAndFlush(any()))
        .thenThrow(new DataIntegrityViolationException("duplicate", constraint));
    assertThatThrownBy(() -> service.register(request)).isInstanceOf(DuplicateEmailException.class);
    when(constraint.getConstraintName()).thenReturn("other_constraint");
    assertThatThrownBy(() -> service.register(request))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}
