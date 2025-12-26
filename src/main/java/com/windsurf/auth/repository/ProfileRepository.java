package com.windsurf.auth.repository;

import com.windsurf.auth.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    
    Optional<Profile> findByEmail(String email);
    
    Optional<Profile> findByMobileNumber(String mobileNumber);
    
    @Query("SELECT p FROM Profile p WHERE p.isActive = true AND p.id = :id")
    Optional<Profile> findActiveById(@Param("id") UUID id);
    
    @Query("SELECT p FROM Profile p WHERE p.isActive = true AND p.email = :email")
    Optional<Profile> findActiveByEmail(@Param("email") String email);
}
