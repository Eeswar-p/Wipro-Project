package com.wipro.talentnext.student.event;

public record StudentRegisteredEvent(
        Long studentId,
        String studentName,
        String department,
        String email,
        double marks
) {
    public String toJson() {
        return "{\"studentId\":" + studentId
                + ",\"studentName\":\"" + escape(studentName) + "\""
                + ",\"department\":\"" + escape(department) + "\""
                + ",\"email\":\"" + escape(email) + "\""
                + ",\"marks\":" + marks + "}";
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
