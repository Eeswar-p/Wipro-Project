package com.sms.result.service;

import com.sms.result.config.GradingProperties;
import com.sms.result.entity.ExamResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator(new GradingProperties());
    }

    @Test
    void computeGrade_allBands() {
        assertThat(calculator.computeGrade(bd(38), bd(55)).grade()).isEqualTo("O");
        assertThat(calculator.computeGrade(bd(35), bd(48)).grade()).isEqualTo("A+");
        assertThat(calculator.computeGrade(bd(30), bd(42)).grade()).isEqualTo("A");
        assertThat(calculator.computeGrade(bd(25), bd(36)).grade()).isEqualTo("B+");
        assertThat(calculator.computeGrade(bd(22), bd(30)).grade()).isEqualTo("B");
        assertThat(calculator.computeGrade(bd(16), bd(24)).grade()).isEqualTo("C");
        assertThat(calculator.computeGrade(bd(10), bd(25)).grade()).isEqualTo("F");
    }

    @Test
    void computeGrade_minExternalFailOverride() {
        // Total = 40+20 = 60 (>= 40), but external 20 < 24 => F
        var outcome = calculator.computeGrade(bd(40), bd(20));
        assertThat(outcome.grade()).isEqualTo("F");
        assertThat(outcome.gradePoint()).isEqualTo(0);
    }

    @Test
    void calculateGpa_zeroCreditGuardAndHalfUpRounding() {
        assertThat(calculator.calculateGpa(List.of())).isEqualByComparingTo("0.00");

        ExamResult r1 = new ExamResult();
        r1.setCredits(4);
        r1.setGradePoint(9);

        ExamResult r2 = new ExamResult();
        r2.setCredits(3);
        r2.setGradePoint(8);

        // (36 + 24) / 7 = 60 / 7 = 8.5714... -> 8.57
        assertThat(calculator.calculateGpa(List.of(r1, r2))).isEqualByComparingTo("8.57");
    }

    private BigDecimal bd(double v) {
        return BigDecimal.valueOf(v);
    }
}

