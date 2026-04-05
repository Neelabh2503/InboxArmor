package com.InboxArmorr.InboxArmor.Repository;


import com.InboxArmorr.InboxArmor.Entity.refreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface refreshTokenRepository extends JpaRepository<refreshToken,Long>
{
    Optional<refreshToken> findByToken(String token);
    Optional<refreshToken> findByuserId(Long userId);
    void deleteByToken(String token);

    @Modifying
    @Query("DELETE FROM refreshToken r WHERE r.token = :token and r.userId= :userId")
    int deleteByRefreshToken(@Param("token") String token, @Param("userId") Long userId);
}
