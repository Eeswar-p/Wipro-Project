import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface StudentRecord {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Component({
  selector: 'app-student',
  imports: [CommonModule, FormsModule],
  template: `
    <section>
      <h2>Students</h2>
      <label>Department:
        <select [(ngModel)]="departmentFilter">
          <option value="">All</option>
          <option value="CSE">CSE</option>
          <option value="ECE">ECE</option>
          <option value="IT">IT</option>
        </select>
      </label>

      <input [(ngModel)]="studentName" placeholder="Student name" />
      <button type="button" (click)="addStudent()">Add Student</button>

      <table style="width:100%;border-collapse:collapse;">
        <thead>
          <tr style="background:#f3f4f6;">
            <th style="border:1px solid #d1d5db;padding:0.5rem;text-align:left;">ID</th>
            <th style="border:1px solid #d1d5db;padding:0.5rem;text-align:left;">Name</th>
            <th style="border:1px solid #d1d5db;padding:0.5rem;text-align:left;">Department</th>
            <th style="border:1px solid #d1d5db;padding:0.5rem;text-align:left;">Email</th>
            <th style="border:1px solid #d1d5db;padding:0.5rem;text-align:left;">Marks</th>
          </tr>
        </thead>
        <tbody>
          @for (s of filteredStudents; track s.studentId) {
            <tr>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.studentId }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.studentName | uppercase }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;" [ngClass]="{ highlighted: s.department === departmentFilter }">{{ s.department }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.email }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.marks | number:'1.1-1' }}%</td>
            </tr>
          }
        </tbody>
      </table>
      @if (filteredStudents.length === 0) {
        <p>No matching students.</p>
      }
      <p>Generated: {{ today | date:'medium' }}</p>
    </section>
  `,
})
export class Student {
  departmentFilter = '';
  studentName = '';
  today = new Date();

  students: StudentRecord[] = [
    { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
    { studentId: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@example.com', marks: 91.0 },
    { studentId: 103, studentName: 'Rohan Verma', department: 'IT', email: 'rohan@example.com', marks: 76.5 },
  ];

  get filteredStudents(): StudentRecord[] {
    return this.departmentFilter
      ? this.students.filter((student) => student.department === this.departmentFilter)
      : this.students;
  }

  addStudent(): void {
    const name = this.studentName.trim();
    if (!name) return;
    const nextId = Math.max(...this.students.map((student) => student.studentId)) + 1;
    this.students = [
      ...this.students,
      { studentId: nextId, studentName: name, department: 'CSE', email: `${name.toLowerCase().replaceAll(' ', '.')}@example.com`, marks: 60 },
    ];
    this.studentName = '';
  }
}
