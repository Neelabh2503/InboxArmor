package com.InboxArmorr.InboxArmor.Repository;

import com.InboxArmorr.InboxArmor.Entity.Emails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailsRepository extends JpaRepository<Emails, Long>
{
    public Boolean  existsByGmailId(String gmailId);
    public Optional<Emails> findByGmailId(String gmailId);
//    @Query("""
//SELECT e.confidenceScore
//FROM EmailMetaData m, Emails e
//WHERE m.gmailId = e.gmailId
//AND m.watchId IN :watchIds
//""")
//    List<Double> findConfidenceScoresByWatchIds(@Param("watchIds") List<Long> watchIds);

    @Query("""
SELECT e.confidenceScore
FROM EmailMetaData m
JOIN Emails e ON m.gmailId = e.gmailId
WHERE m.watch.id IN :watchIds
""")
    List<Double> findConfidenceScoresByWatchIds(@Param("watchIds") List<Long> watchIds);
}
