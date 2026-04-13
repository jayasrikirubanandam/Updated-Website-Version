package com.v2.portalnewversion;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUserName(String userName);
    Optional<UserAccount> findByUserId(String userId);
    Optional<UserAccount> findByEmail(String email);
    boolean existsByUserName(String userName);
    boolean existsByUserId(String userId);
    boolean existsByEmail(String email);
    List<UserAccount> findByStatusIn(List<String> statuses);
}
