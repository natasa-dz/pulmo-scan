import { Routes } from '@angular/router';
import { DiagnosisComponent } from './pages/diagnosis/diagnosis.component';
import { BackwardChatComponent } from './pages/backward-chat/backward-chat.component';

export const routes: Routes = [
  { path: '', redirectTo: 'diagnosis', pathMatch: 'full' },
  { path: 'diagnosis', component: DiagnosisComponent },
  { path: 'diagnosis/backward', component: BackwardChatComponent }
];
