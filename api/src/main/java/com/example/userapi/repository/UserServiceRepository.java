package com.example.userapi.repository;

import com.example.userapi.entity.UserService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface UserServiceRepository extends JpaRepository<UserService, Long> {
    @Query("""
            select assignment from UserService assignment join fetch assignment.service
            where assignment.user.id = :userId and assignment.active = true
            order by assignment.id
            """)
    List<UserService> findActiveByUserId(Long userId);

    Optional<UserService> findByUserIdAndServiceIdAndActiveTrue(Long userId, Long serviceId);
}
