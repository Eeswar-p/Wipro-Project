package com.sms.attendance.client;

import com.sms.attendance.config.FeignClientConfig;
import com.sms.attendance.dto.EnrollmentDto;
import com.sms.attendance.dto.OfferingDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "COURSE-SERVICE", configuration = FeignClientConfig.class)
public interface CourseClient {

    @GetMapping("/api/offerings/{offeringId}")
    OfferingDto getOfferingById(@PathVariable("offeringId") Long offeringId);

    @GetMapping("/api/offerings")
    List<OfferingDto> getOfferingsByIds(@RequestParam("ids") String idsCsv);

    @GetMapping("/api/enrollments/offering/{offeringId}")
    List<EnrollmentDto> getOfferingEnrollments(@PathVariable("offeringId") Long offeringId);
}

