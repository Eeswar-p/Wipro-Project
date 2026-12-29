import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-student-detail',
  template: `
    <section>
      <h2>Student Details</h2>
      @if (studentId) {
        <p>Loading student {{ studentId }} from the Spring Boot REST API...</p>
      } @else {
        <p>Student ID was not provided.</p>
      }
    </section>
  `,
})
export class StudentDetail {
  private readonly route = inject(ActivatedRoute);
  readonly studentId = this.route.snapshot.paramMap.get('id');
}
