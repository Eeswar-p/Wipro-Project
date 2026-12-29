import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-student-registration',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()">
      <label>Student Name
        <input formControlName="studentName" />
      </label>
      <label>Email
        <input formControlName="email" type="email" />
      </label>
      <label>Marks
        <input formControlName="marks" type="number" />
      </label>
      <button type="submit" [disabled]="form.invalid">Submit</button>
    </form>
    @if (submitted) {
      <p>Registered {{ submitted.studentName }} with {{ submitted.marks }} marks.</p>
    }
  `,
})
export class StudentRegistration {
  readonly form;
  submitted: { studentName: string; marks: number } | null = null;

  constructor(private readonly fb: FormBuilder) {
    this.form = this.fb.nonNullable.group({
      studentName: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      marks: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    });
  }

  submit(): void {
    if (this.form.valid) {
      this.submitted = this.form.getRawValue();
    }
  }
}
