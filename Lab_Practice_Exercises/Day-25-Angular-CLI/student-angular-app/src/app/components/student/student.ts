import { Component } from '@angular/core';

interface StudentRecord {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Component({
  selector: 'app-student',
  template: `
    <section>
      <h2>Students</h2>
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
          @for (s of students; track s.studentId) {
            <tr>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.studentId }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.studentName }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.department }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.email }}</td>
              <td style="border:1px solid #d1d5db;padding:0.5rem;">{{ s.marks }}%</td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class Student {
  students: StudentRecord[] = [
    { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
    { studentId: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@example.com', marks: 91.0 },
    { studentId: 103, studentName: 'Rohan Verma', department: 'IT', email: 'rohan@example.com', marks: 76.5 },
  ];
}
