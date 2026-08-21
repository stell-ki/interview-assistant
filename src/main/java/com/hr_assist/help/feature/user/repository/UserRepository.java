package com.hr_assist.help.feature.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hr_assist.help.feature.user.entity.UserEntity;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
}