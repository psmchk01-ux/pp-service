package com.paysmpoint.ppservice.api.controller;


import com.paysmpoint.ppservice.api.dto.ConsentSubmitDto;
import com.paysmpoint.ppservice.service.ConsentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Log4j2
@Controller
@RequiredArgsConstructor
public class ConsentViewController {

    private final ConsentService consentService;

    // 약관동의 화면 (iFrame)
    @GetMapping("/pp/consent")
    public String consentPage(@RequestParam("shop_id") String shopId,
                              @RequestParam ("ci")String ci,
                              @RequestParam("member_id") String memberId,
                              @RequestParam("mname") String mname,
                              @RequestParam("email") String email,
                              @RequestParam("phone") String phone,
                              @RequestParam("callbackUrl") String callbackUrl,
                              Model model) {
        log.info("^^ consent : {}, {}, {}, {}, {}, {}, {} ", shopId,ci,memberId,mname,email,phone,callbackUrl);
        model.addAttribute("shopId", shopId);
        model.addAttribute("ci", ci);
        model.addAttribute("memberId", memberId);
        model.addAttribute("mname", mname);
        model.addAttribute("email", email);
        model.addAttribute("phone", phone);
        model.addAttribute("callbackUrl", callbackUrl);

        return "consent"; // templates/consent.html

    }


    // 약관동의 제출
    @PostMapping("/pp/consent/submit")
    public String submitConsent(ConsentSubmitDto dto, Model model) {

        log.info("^^ submitConsent-dto : {} ", dto.toString());

        var result = consentService.submitAndNotify(dto);

        log.info("^^ result : {} ", result.toString());

        model.addAttribute("memberIdx",     result.memberIdx());
        model.addAttribute("accessToken",   result.accessToken());
        model.addAttribute("refreshToken",  result.refreshToken());
        model.addAttribute("accessExp",     result.accessExpiresAt());
        model.addAttribute("refreshExp",    result.refreshExpiresAt());

        return "consent_done";   // templates/consent_done.html
    }



}
