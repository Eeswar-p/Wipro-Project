package com.sms.attendance.client;

import com.sms.attendance.config.FeignClientConfig;
import com.sms.attendance.dto.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "STUDENT-SERVICE", configuration = FeignClientConfig.class)
public interface StudentClient {

    @GetMapping("/api/students/me")
    StudentDto getMyProfile();

    @GetMapping("/api/students/{id}")
    StudentDto getStudentById(@PathVariable("id") Long id);
}

