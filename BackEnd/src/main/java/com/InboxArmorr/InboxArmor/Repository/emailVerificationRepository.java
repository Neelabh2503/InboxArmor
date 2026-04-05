package com.InboxArmorr.InboxArmor.Repository;

import com.InboxArmorr.InboxArmor.Dto.TokenPair;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface emailVerificationRepository extends JpaRepository<VerificationToken,Long>
{
    Optional<VerificationToken> findByToken(String token);
    @Modifying
    @Query("DELETE FROM VerificationToken v WHERE v.token = :token")
    void deleteByToken(@Param("token") String token);
    void deleteByUser(User user);

    Optional<VerificationToken> findByUser_UserId(Long userId);
}
