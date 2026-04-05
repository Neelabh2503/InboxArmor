package com.InboxArmorr.InboxArmor.Repository;

import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OauthWatchRepository  extends JpaRepository<OauthWatch, Optional>
{
    Optional<OauthWatch> findByUserAndEmail(User user, String gmail);
    List<OauthWatch> findAllByEmail(String email);
    List<OauthWatch> findAllByUser(User user);
}
