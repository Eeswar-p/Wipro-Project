package com.sms.attendance.client;

import com.sms.attendance.config.FeignClientConfig;
import com.sms.attendance.dto.AssignmentCheckDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "FACULTY-SERVICE", configuration = FeignClientConfig.class)
public interface FacultyClient {

    @GetMapping("/api/faculty/assignments/check")
    AssignmentCheckDto checkAssignment(@RequestParam("offeringId") Long offeringId, @RequestParam("authUserId") Long authUserId);
}

