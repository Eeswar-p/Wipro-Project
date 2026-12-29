package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.client.CourseClient;
import com.wipro.talentnext.student.client.StudentClient;
import com.wipro.talentnext.student.dto.CourseDTO;
import com.wipro.talentnext.student.dto.MarksDetailResponse;
import com.wipro.talentnext.student.dto.StudentDTO;
import com.wipro.talentnext.student.entity.Marks;
import com.wipro.talentnext.student.repository.MarksRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {
    private final MarksRepository marksRepository;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    public MarksService(MarksRepository marksRepository, StudentClient studentClient, CourseClient courseClient) {
        this.marksRepository = marksRepository;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
    }

    public List<Marks> getAllMarks() { return marksRepository.findAll(); }
    public List<Marks> getMarksByStudentId(Long studentId) { return marksRepository.findByStudentId(studentId); }

    public List<MarksDetailResponse> getMarksDetailsByStudentId(Long studentId) {
        StudentDTO student = studentClient.getStudentById(studentId);
        return marksRepository.findByStudentId(studentId).stream()
                .map(m -> {
                    CourseDTO course = courseClient.getCourseById(m.getCourseId());
                    return new MarksDetailResponse(m.getMarksId(), m.getScore(), student, course);
                })
                .toList();
    }

    public Marks saveMarks(Marks marks) {
        marks.setMarksId(null);
        return marksRepository.save(marks);
    }

    public void deleteMarks(Long id) { marksRepository.deleteById(id); }
}
