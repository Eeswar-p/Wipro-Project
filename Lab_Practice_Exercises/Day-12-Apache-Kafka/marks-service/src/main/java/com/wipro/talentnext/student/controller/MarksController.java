package com.wipro.talentnext.student.controller;

import com.wipro.talentnext.student.dto.MarksDetailResponse;
import com.wipro.talentnext.student.entity.Marks;
import com.wipro.talentnext.student.event.StudentEventConsumer;
import com.wipro.talentnext.student.service.MarksService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/marks")
public class MarksController {
    private final MarksService marksService;
    private final StudentEventConsumer studentEventConsumer;

    public MarksController(MarksService marksService, StudentEventConsumer studentEventConsumer) {
        this.marksService = marksService;
        this.studentEventConsumer = studentEventConsumer;
    }

    @GetMapping
    public ResponseEntity<List<Marks>> getAllMarks() {
        return ResponseEntity.ok(marksService.getAllMarks());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Marks>> getMarksByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(marksService.getMarksByStudentId(studentId));
    }

    @GetMapping("/student/{studentId}/details")
    public ResponseEntity<List<MarksDetailResponse>> getMarksDetailsByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(marksService.getMarksDetailsByStudentId(studentId));
    }

    @GetMapping("/events")
    public ResponseEntity<List<String>> getReceivedStudentEvents() {
        return ResponseEntity.ok(studentEventConsumer.getReceivedEvents());
    }

    @PostMapping
    public ResponseEntity<Marks> saveMarks(@RequestBody Marks marks) {
        return ResponseEntity.status(HttpStatus.CREATED).body(marksService.saveMarks(marks));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMarks(@PathVariable Long id) {
        marksService.deleteMarks(id);
        return ResponseEntity.noContent().build();
    }
}
