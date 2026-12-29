import { Routes } from '@angular/router';
import { Home } from './components/home/home';
import { Student } from './components/student/student';
import { StudentRegistration } from './components/student-registration/student-registration';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'students', component: Student },
  { path: 'add-student', component: StudentRegistration },
];
