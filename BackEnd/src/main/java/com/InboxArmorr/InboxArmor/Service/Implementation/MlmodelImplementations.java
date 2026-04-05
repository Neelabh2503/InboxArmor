package com.InboxArmorr.InboxArmor.Service.Implementation;


import com.InboxArmorr.InboxArmor.Dto.MLmodelRequestDto;
import com.InboxArmorr.InboxArmor.Dto.MLmodelResponseDto;
import com.InboxArmorr.InboxArmor.Entity.EmailMetaData;
import com.InboxArmorr.InboxArmor.Entity.Emails;
import com.InboxArmorr.InboxArmor.Repository.EmailMetaDataRepository;
import com.InboxArmorr.InboxArmor.Repository.EmailsRepository;
import com.InboxArmorr.InboxArmor.Service.MLmodelService;
import org.springframework.http.HttpHeaders;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;


@Service
@RequiredArgsConstructor
public class MlmodelImplementations implements MLmodelService
{
    private final EmailMetaDataRepository emailMetaDataRepository;
    private final RestTemplate restTemplate;
    private final EmailsRepository emailsRepository;

    @Value("${spring.mlModel.uri}")
    private String mlURI;

    @Override
    public void SendRequest(String gmailId) {

        Emails email = emailsRepository
                .findByGmailId(gmailId)
                .orElseThrow(() -> new RuntimeException("Mail not found"));

        List<EmailMetaData> metas =
                emailMetaDataRepository.findAllByGmailId(gmailId);

        MLmodelRequestDto request = new MLmodelRequestDto();
        request.setText(email.getBody());
        request.setSubject(metas.get(0).getSubject());
        request.setSender(metas.get(0).getFromAddress());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<MLmodelRequestDto> entity = new HttpEntity<>(request, headers);
        System.out.println("Sending  for process "+gmailId);

        ResponseEntity<MLmodelResponseDto> response =
                restTemplate.postForEntity(
                        mlURI,
                        entity,
                        MLmodelResponseDto.class
                );
        System.out.println("Processed, Now entering the sving block...");
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null)
        {
            MLmodelResponseDto body = response.getBody();
            email.setVerdict(body.getFinal_decision());
            email.setHighlightedText(body.getHighlighted_text());
            email.setSuggestions(body.getSuggestion());
            email.setReasoning(body.getReasoning());
            email.setConfidenceScore(body.getConfidence());
            email.setIsProcessed(true);
            System.out.println("Email Processed");
            emailsRepository.save(email);
        }
        else {

            throw new RuntimeException("ML API Failed");
        }
    }
}
