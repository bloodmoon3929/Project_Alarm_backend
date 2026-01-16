package com.alarm.together.repository;

import com.alarm.together.entity.TestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestUserRepository extends JpaRepository<TestUser, Long> {
    Optional<TestUser> findByEmail(String email);
    List<TestUser> findByName(String name);
}
