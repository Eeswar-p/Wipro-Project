import { Component, signal, computed } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCardModule } from '@angular/material/card';

export interface StudentRow {
  id: number;
  name: string;
  department: string;
  marks: number;
}

@Component({
  selector: 'app-root',
  imports: [
    RouterOutlet,
    MatToolbarModule,
    MatButtonModule,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatCardModule,
  ],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  displayedColumns = ['id', 'name', 'department', 'marks'];
  filterText = signal('');
  students = signal<StudentRow[]>([
    { id: 1, name: 'Aarav Sharma', department: 'CSE', marks: 88.5 },
    { id: 2, name: 'Priya Nair', department: 'ECE', marks: 92.0 },
    { id: 3, name: 'Rohan Verma', department: 'IT', marks: 76.5 },
  ]);

  filteredStudents = computed(() => {
    const q = this.filterText().toLowerCase();
    return this.students().filter(
      (s) => s.name.toLowerCase().includes(q) || s.department.toLowerCase().includes(q)
    );
  });

  onFilter(event: Event) {
    this.filterText.set((event.target as HTMLInputElement).value);
  }
}
