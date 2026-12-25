
package com.vyloop.backend.repository;

import com.vyloop.backend.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmailForUpdate(@Param("email") String email);

    @Modifying
    @Query("""
        UPDATE User u
        SET u.points = COALESCE(u.points, 0) + :amount
        WHERE u.id = :userId
    """)
    int addPoints(
            @Param("userId") Long userId,
            @Param("amount") int amount);

    boolean existsByEmail(String email);

    List<User> findTop20ByNameContainingIgnoreCaseAndIdNot(
            String name, Long id
    );

    List<User> findByPhoneNumberAndPhoneVerifiedTrue(
            String phoneNumber
    );
}
