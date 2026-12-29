import { Routes } from '@angular/router';
import { Home } from './components/home/home';
import { Student } from './components/student/student';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'students', component: Student },
];
