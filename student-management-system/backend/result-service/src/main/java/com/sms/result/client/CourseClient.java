package com.sms.result.client;

import com.sms.result.config.FeignClientConfig;
import com.sms.result.dto.CourseDto;
import com.sms.result.dto.EnrollmentDto;
import com.sms.result.dto.OfferingDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "COURSE-SERVICE", configuration = FeignClientConfig.class)
public interface CourseClient {

    @GetMapping("/api/offerings/{offeringId}")
    OfferingDto getOfferingById(@PathVariable("offeringId") Long offeringId);

    @GetMapping("/api/courses/{courseId}")
    CourseDto getCourseById(@PathVariable("courseId") Long courseId);

    @GetMapping("/api/offerings")
    List<OfferingDto> listOfferings(
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "academicTerm", required = false) String academicTerm,
            @RequestParam(value = "semester", required = false) Integer semester
    );

    @GetMapping("/api/enrollments/offering/{offeringId}")
    List<EnrollmentDto> getOfferingEnrollments(@PathVariable("offeringId") Long offeringId);
}
