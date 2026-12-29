import { Injectable } from '@angular/core';

export interface StudentRecord {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: StudentRecord[] = [
    { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
  ];

  getStudents(): StudentRecord[] {
    return this.students;
  }

  getStudentById(id: number): StudentRecord | undefined {
    return this.students.find((student) => student.studentId === id);
  }

  addStudent(student: StudentRecord): void {
    this.students = [...this.students, student];
  }

  updateStudent(student: StudentRecord): void {
    this.students = this.students.map((item) => item.studentId === student.studentId ? student : item);
  }

  deleteStudent(id: number): void {
    this.students = this.students.filter((student) => student.studentId !== id);
  }
}
