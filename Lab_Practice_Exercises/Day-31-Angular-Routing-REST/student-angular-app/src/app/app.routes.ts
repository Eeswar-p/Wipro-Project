import { Routes } from '@angular/router';
import { Home } from './components/home/home';
import { Student } from './components/student/student';
import { StudentDetail } from './components/student-detail/student-detail';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'students', component: Student },
  { path: 'students/:id', component: StudentDetail },
  { path: 'add-student', component: Student },
];
