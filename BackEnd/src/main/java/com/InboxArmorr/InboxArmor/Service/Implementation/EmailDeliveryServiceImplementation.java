package com.InboxArmorr.InboxArmor.Service.Implementation;

import com.InboxArmorr.InboxArmor.Dto.EmailMetaDto;
import com.InboxArmorr.InboxArmor.Dto.connectedAccountsDto;
import com.InboxArmorr.InboxArmor.Dto.fullEmailDto;
import com.InboxArmorr.InboxArmor.Entity.EmailMetaData;
import com.InboxArmorr.InboxArmor.Entity.Emails;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Repository.EmailMetaDataRepository;
import com.InboxArmorr.InboxArmor.Repository.EmailsRepository;
import com.InboxArmorr.InboxArmor.Repository.OauthWatchRepository;
import com.InboxArmorr.InboxArmor.Repository.userRepository;
import com.InboxArmorr.InboxArmor.Service.EmailDeliveryService;
import com.InboxArmorr.InboxArmor.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailDeliveryServiceImplementation implements EmailDeliveryService
{
    private final JwtUtil jwtUtil;
    private final userRepository userRepository;
    private final OauthWatchRepository  oauthWatchRepository;
    private final EmailMetaDataRepository emailMetaDataRepository;
    private final ModelMapper modelMapper;
    private final EmailsRepository emailsRepository;
    @Override
    public Page<EmailMetaDto> getEmails(String targetEmail, int pageNo, int size, HttpServletRequest httpServletRequest)
    {
        Long uid=jwtUtil.getUserId(httpServletRequest);
        User user = userRepository.findById(uid).orElseThrow(() -> new RuntimeException("User not found"));
//        System.out.println(user);
        OauthWatch watch=oauthWatchRepository.findByUserAndEmail(user,targetEmail).orElseThrow(()-> new RuntimeException("The Requested Account is not linked with the user"));

        Pageable pageable = PageRequest.of(pageNo-1, size, Sort.by("date").descending());

//        Page<EmailMetaData> page=emailMetaDataRepository.findByWatch(watch,pageable);
        Page<EmailMetaData> page = emailMetaDataRepository.findByWatchWithEmail(watch, pageable);
//        return page.map(meta -> modelMapper.map(meta, EmailMetaDto.class));

        return page.map(meta -> {
            EmailMetaDto dto = modelMapper.map(meta, EmailMetaDto.class);

            if(meta.getEmail() != null)
                dto.setConfidenceScore(meta.getEmail().getConfidenceScore());

            return dto;
        });
    }

    @Override
    public connectedAccountsDto fetchConnectedAccounts(HttpServletRequest httpServletRequest)
    {
        Long uid=jwtUtil.getUserId(httpServletRequest);
        User user = userRepository.findById(uid).orElseThrow(() -> new RuntimeException("User not found"));

        List<OauthWatch> watches=oauthWatchRepository.findAllByUser(user);
        List<String> connectedAccounts=new ArrayList<>();
        for(OauthWatch watch : watches)
            connectedAccounts.add(watch.getEmail());
        return new connectedAccountsDto(connectedAccounts);
    }

    @Override
    public fullEmailDto fetchFullEmail(String gmailId)
    {
        Emails gmail=emailsRepository.findByGmailId(gmailId).orElseThrow(() -> new RuntimeException("Email not found"));

        return modelMapper.map(gmail, fullEmailDto.class);
    }
}
