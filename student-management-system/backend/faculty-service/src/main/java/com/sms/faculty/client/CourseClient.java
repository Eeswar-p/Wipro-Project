package com.sms.faculty.client;

import com.sms.faculty.config.FeignClientConfig;
import com.sms.faculty.dto.OfferingSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "COURSE-SERVICE", configuration = FeignClientConfig.class)
public interface CourseClient {

    @GetMapping("/api/offerings/{offeringId}")
    OfferingSummaryDto getOfferingById(@PathVariable("offeringId") Long offeringId);

    @GetMapping("/api/offerings")
    List<OfferingSummaryDto> getOfferingsByIds(@RequestParam("ids") String idsCsv);
}
