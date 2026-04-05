package com.InboxArmorr.InboxArmor.Repository;

import com.InboxArmorr.InboxArmor.Entity.EmailMetaData;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface EmailMetaDataRepository extends JpaRepository<EmailMetaData, Long>
{
    Boolean existsByGmailIdAndWatchId(String gmailId, Long watch);
    Page<EmailMetaData> findByWatch(OauthWatch watch, Pageable pageable);
    List<EmailMetaData> findAllByGmailId(String gmailId);

    @Query("""
SELECT m
FROM EmailMetaData m
JOIN m.email e
WHERE m.watch = :watch
""")
    Page<EmailMetaData> findByWatchWithEmail(@Param("watch") OauthWatch watch, Pageable pageable);
}
