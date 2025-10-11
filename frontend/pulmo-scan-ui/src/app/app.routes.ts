import { Routes } from '@angular/router';

import { DiagnosisComponent } from './pages/diagnosis/diagnosis.component';

export const routes: Routes = [
  { path: '', redirectTo: 'diagnosis', pathMatch: 'full' },
  { path: 'diagnosis', component: DiagnosisComponent },
];
