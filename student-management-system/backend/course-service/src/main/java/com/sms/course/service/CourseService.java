package com.sms.course.service;

import com.sms.common.dto.ApiPageResponse;
import com.sms.common.exception.ConflictException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.course.dto.*;
import com.sms.course.entity.Course;
import com.sms.course.entity.CourseOffering;
import com.sms.course.entity.Department;
import com.sms.course.repository.CourseOfferingRepository;
import com.sms.course.repository.CourseRepository;
import com.sms.course.repository.DepartmentRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class CourseService {

    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final CourseOfferingRepository offeringRepository;

    public CourseService(
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository,
            CourseOfferingRepository offeringRepository
    ) {
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.offeringRepository = offeringRepository;
    }

    // --- Departments ---

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments() {
        return departmentRepository.findAll().stream().map(DepartmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartment(Long id) {
        return DepartmentResponse.from(findDepartment(id));
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        String name = request.name().trim();
        if (departmentRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Department code already exists: " + code);
        }
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Department name already exists: " + name);
        }
        Department dept = new Department();
        dept.setCode(code);
        dept.setName(name);
        dept.setHodFacultyId(request.hodFacultyId());
        dept.setActive(true);
        return DepartmentResponse.from(departmentRepository.save(dept));
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department dept = findDepartment(id);
        dept.setCode(request.code().trim().toUpperCase(Locale.ROOT));
        dept.setName(request.name().trim());
        dept.setHodFacultyId(request.hodFacultyId());
        return DepartmentResponse.from(departmentRepository.save(dept));
    }

    @Transactional
    public void deactivateDepartment(Long id) {
        Department dept = findDepartment(id);
        dept.setActive(false);
        departmentRepository.save(dept);
    }

    // --- Courses ---

    @Transactional(readOnly = true)
    public ApiPageResponse<CourseResponse> listCourses(Long departmentId, Integer semester, String q, Pageable pageable) {
        Specification<Course> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (semester != null) {
                predicates.add(cb.equal(root.get("semester"), semester));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("code")), pattern),
                        cb.like(cb.lower(root.get("title")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Course> page = courseRepository.findAll(spec, pageable);
        List<CourseResponse> content = page.getContent().stream().map(CourseResponse::from).toList();
        return new ApiPageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourse(Long id) {
        return CourseResponse.from(findCourse(id));
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Course code already exists: " + code);
        }
        Department dept = findDepartment(request.departmentId());
        Course course = new Course();
        course.setDepartment(dept);
        course.setCode(code);
        course.setTitle(request.title().trim());
        course.setCredits(request.credits());
        course.setSemester(request.semester());
        course.setDescription(request.description());
        course.setActive(true);
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourse(id);
        Department dept = findDepartment(request.departmentId());
        course.setDepartment(dept);
        course.setCode(request.code().trim().toUpperCase(Locale.ROOT));
        course.setTitle(request.title().trim());
        course.setCredits(request.credits());
        course.setSemester(request.semester());
        course.setDescription(request.description());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void deactivateCourse(Long id) {
        Course course = findCourse(id);
        course.setActive(false);
        courseRepository.save(course);
    }

    // --- Offerings ---

    @Transactional(readOnly = true)
    public List<OfferingResponse> listOfferings(
            Integer semester,
            Long departmentId,
            String academicTerm,
            Boolean enrollmentOpen,
            String idsCsv
    ) {
        if (idsCsv != null && !idsCsv.isBlank()) {
            List<Long> ids = Arrays.stream(idsCsv.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::valueOf)
                    .toList();
            return offeringRepository.findByIdIn(ids).stream().map(OfferingResponse::from).toList();
        }
        Specification<CourseOffering> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (semester != null) {
                predicates.add(cb.equal(root.get("course").get("semester"), semester));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("course").get("department").get("id"), departmentId));
            }
            if (academicTerm != null && !academicTerm.isBlank()) {
                predicates.add(cb.equal(root.get("academicTerm"), academicTerm.trim()));
            }
            if (enrollmentOpen != null) {
                predicates.add(cb.equal(root.get("enrollmentOpen"), enrollmentOpen));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return offeringRepository.findAll(spec).stream().map(OfferingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OfferingResponse getOffering(Long id) {
        return OfferingResponse.from(findOffering(id));
    }

    @Transactional
    public OfferingResponse createOffering(OfferingRequest request) {
        Course course = findCourse(request.courseId());
        String term = request.academicTerm().trim();
        String section = (request.section() != null && !request.section().isBlank())
                ? request.section().trim().toUpperCase(Locale.ROOT)
                : "A";
        if (offeringRepository.existsByCourseIdAndAcademicTermAndSection(course.getId(), term, section)) {
            throw new ConflictException("Offering already exists for course=" + course.getCode() + ", term=" + term + ", section=" + section);
        }
        CourseOffering offering = new CourseOffering();
        offering.setCourse(course);
        offering.setAcademicTerm(term);
        offering.setSection(section);
        offering.setMaxSeats(request.maxSeats());
        offering.setEnrolledCount(0);
        offering.setEnrollmentOpen(request.enrollmentOpen() == null || request.enrollmentOpen());
        return OfferingResponse.from(offeringRepository.save(offering));
    }

    @Transactional
    public OfferingResponse updateOffering(Long id, OfferingRequest request) {
        CourseOffering offering = findOffering(id);
        Course course = findCourse(request.courseId());
        offering.setCourse(course);
        offering.setAcademicTerm(request.academicTerm().trim());
        if (request.section() != null && !request.section().isBlank()) {
            offering.setSection(request.section().trim().toUpperCase(Locale.ROOT));
        }
        offering.setMaxSeats(request.maxSeats());
        if (request.enrollmentOpen() != null) {
            offering.setEnrollmentOpen(request.enrollmentOpen());
        }
        return OfferingResponse.from(offeringRepository.save(offering));
    }

    @Transactional
    public OfferingResponse updateOfferingStatus(Long id, boolean enrollmentOpen) {
        CourseOffering offering = findOffering(id);
        offering.setEnrollmentOpen(enrollmentOpen);
        return OfferingResponse.from(offeringRepository.save(offering));
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    private CourseOffering findOffering(Long id) {
        return offeringRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course offering not found with id: " + id));
    }
}

