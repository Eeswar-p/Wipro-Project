package com.sms.result.service;

import com.sms.result.config.GradingProperties;
import com.sms.result.entity.ExamResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class GradeCalculator {

    private final GradingProperties properties;

    public GradeCalculator(GradingProperties properties) {
        this.properties = properties;
    }

    public record GradeOutcome(BigDecimal totalMarks, String grade, int gradePoint) {
    }

    public GradeOutcome computeGrade(BigDecimal internalMarks, BigDecimal externalMarks) {
        BigDecimal total = internalMarks.add(externalMarks).setScale(2, RoundingMode.HALF_UP);
        if (externalMarks.compareTo(properties.getPassMinExternal()) < 0
                || total.compareTo(properties.getPassMinTotal()) < 0) {
            return new GradeOutcome(total, "F", 0);
        }
        double t = total.doubleValue();
        if (t >= 90.0) return new GradeOutcome(total, "O", 10);
        if (t >= 80.0) return new GradeOutcome(total, "A+", 9);
        if (t >= 70.0) return new GradeOutcome(total, "A", 8);
        if (t >= 60.0) return new GradeOutcome(total, "B+", 7);
        if (t >= 50.0) return new GradeOutcome(total, "B", 6);
        return new GradeOutcome(total, "C", 5);
    }

    public BigDecimal calculateGpa(List<ExamResult> results) {
        int totalCredits = 0;
        long weightedPoints = 0;
        for (ExamResult r : results) {
            totalCredits += r.getCredits();
            int gp = r.getGradePoint() != null ? r.getGradePoint() : 0;
            weightedPoints += (long) r.getCredits() * gp;
        }
        if (totalCredits == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(weightedPoints)
                .divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP);
    }

    public int calculateEarnedCredits(List<ExamResult> results) {
        return results.stream()
                .filter(r -> r.getGradePoint() != null && r.getGradePoint() > 0)
                .mapToInt(ExamResult::getCredits)
                .sum();
    }
}

