package com.sms.course.client;

import com.sms.course.config.FeignClientConfig;
import com.sms.course.dto.StudentSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "STUDENT-SERVICE", configuration = FeignClientConfig.class)
public interface StudentClient {

    @GetMapping("/api/students/me")
    StudentSummaryDto getMyProfile();

    @GetMapping("/api/students/{studentId}")
    StudentSummaryDto getStudentById(@PathVariable("studentId") Long studentId);
}
