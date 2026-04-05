package com.InboxArmorr.InboxArmor.Repository;

import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Enum.OAuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OAuthTokensRepository extends JpaRepository<OauthTokens, Long>
{
    Optional<OauthTokens> findByUserAndProviderAndEmail(User user, OAuthProvider provider,String email);
    Optional<OauthTokens> findByUserAndEmail(User user, String email);
    Optional<OauthTokens> findByRefreshToken(String  refreshToken);
}
