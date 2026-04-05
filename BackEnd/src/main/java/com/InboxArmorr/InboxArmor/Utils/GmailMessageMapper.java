package com.InboxArmorr.InboxArmor.Utils;


import com.InboxArmorr.InboxArmor.Entity.Attachments;
import com.InboxArmorr.InboxArmor.Entity.EmailMetaData;
import com.InboxArmorr.InboxArmor.Entity.Emails;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Enum.MailContentType;
import com.InboxArmorr.InboxArmor.Repository.AttachmentsRepository;
import com.InboxArmorr.InboxArmor.Repository.EmailMetaDataRepository;
import com.InboxArmorr.InboxArmor.Repository.EmailsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class GmailMessageMapper {

    private final EmailMetaDataRepository metaRepo;
    private final EmailsRepository emailRepo;
    private final AttachmentsRepository attachmentRepo;

    private final base64Decoder base64Decoder;


    @Transactional
    public void saveMessage(JsonNode message, OauthWatch watch) throws Exception {

        String gmailId = message.path("id").asText(null);
        if (gmailId == null) return;

        if (metaRepo.existsByGmailIdAndWatchId(gmailId, watch.getId())) return;

        Emails email = emailRepo.findByGmailId(gmailId).orElse(null);

        if (email == null) {
            try {
                Emails newEmail = new Emails();
                newEmail.setGmailId(gmailId);

                String body = extractBody(message.path("payload"));
                newEmail.setBody(body);
                newEmail.setContentType(
                        body != null && body.contains("<html")
                                ? MailContentType.HTML
                                : MailContentType.PLAIN
                );
                email = emailRepo.save(newEmail);

            }
            catch (DataIntegrityViolationException ex)
            {
                email = emailRepo.findByGmailId(gmailId)
                        .orElseThrow();
            }
        }
        EmailMetaData meta = new EmailMetaData();
        meta.setGmailId(gmailId);
        meta.setWatch(watch);
        meta.setThreadId(message.path("threadId").asText());
        meta.setSnippet(message.path("snippet").asText());
        meta.setDate(Instant.ofEpochMilli(
                message.path("internalDate").asLong()
        ));

        extractHeaders(message, meta);

//        meta.setIsRead(!message.path("labelIds")
//                .toString().contains("UNREAD"));
        meta.setIsRead(true);
        meta.setIsStarred(message.path("labelIds")
                .toString().contains("STARRED"));

        meta.setEmail(email);
        email.getMetaDataList().add(meta);

        metaRepo.save(meta);

        extractAttachments(message.path("payload"), gmailId);
    }

    private void extractHeaders(JsonNode message, EmailMetaData meta)
    {
        JsonNode headers = message.path("payload").path("headers");
        for (JsonNode h : headers)
        {
            String name = h.path("name").asText();
            String val  = h.path("value").asText();
            switch (name)
            {
                case "From" -> meta.setFromAddress(val);
                case "To" -> meta.setToAddress(val);
                case "Subject" -> meta.setSubject(val);
                case "Date" -> {
                    try {
                        meta.setDate(parseDate(val));
                    } catch (Exception ignored) {}
                }
            }
        }
    }
    private String extractBody(JsonNode payload) throws Exception
    {
        return findBody(payload);
    }

    private String findBody(JsonNode part) throws Exception
    {
        String mime = part.path("mimeType").asText();
        if ("text/html".equals(mime) || "text/plain".equals(mime))
        {
            String data = part.path("body").path("data").asText(null);
            if (data != null)
            {
                return base64Decoder.decode(data);
            }
        }

        if (part.has("parts"))
        {
            for (JsonNode p : part.path("parts"))
            {
                String res = findBody(p);
                if (res != null)
                    return res;
            }
        }
        return null;
    }

    private void extractAttachments(JsonNode payload, String gmailId)
    {
        scanParts(payload, gmailId);
    }
    private void scanParts(JsonNode part, String gmailId)
    {
        String fileName = part.path("filename").asText();
        if (!fileName.isEmpty())
        {
            Attachments att = new Attachments();
            att.setGmailId(gmailId);
            att.setGmailAttachmentId(part.path("body").path("attachmentId").asText());
            att.setFileName(fileName);
            att.setMimeType(part.path("mimeType").asText());
            att.setSize(part.path("body").path("size").asLong());
            attachmentRepo.save(att);
        }
        if (part.has("parts"))
        {
            for (JsonNode p : part.path("parts"))
            {
                scanParts(p, gmailId);
            }
        }
    }

    private Instant parseDate(String dateStr) throws Exception
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);
        ZonedDateTime zdt = ZonedDateTime.parse(dateStr, formatter);
        return zdt.toInstant();
    }
}
