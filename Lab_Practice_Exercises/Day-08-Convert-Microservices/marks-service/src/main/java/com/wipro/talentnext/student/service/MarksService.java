package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.entity.Marks;
import com.wipro.talentnext.student.repository.MarksRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {
    private final MarksRepository marksRepository;

    public MarksService(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
    }

    public List<Marks> getAllMarks() { return marksRepository.findAll(); }
    public List<Marks> getMarksByStudentId(Long studentId) { return marksRepository.findByStudentId(studentId); }

    public Marks saveMarks(Marks marks) {
        marks.setMarksId(null);
        return marksRepository.save(marks);
    }

    public void deleteMarks(Long id) { marksRepository.deleteById(id); }
}
