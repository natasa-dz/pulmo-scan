import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environment/environment';
import { Finding} from '../models/finding.model';
import {Patient} from '../models/patient.model';
import {Symptom} from '../models/symptom.model';

@Injectable({ providedIn: 'root' })
export class DiagnosisService {
  private http = inject(HttpClient);
  private baseUrl = environment.api;

  forwardDiagnosis(patient: Patient): Observable<Finding[]> {
    return this.http.post<Finding[]>(`${this.baseUrl}/forward/asthma`, patient);
  }

  backwardDiagnosis(patient: Patient): Observable<Finding[]> {
    return this.http.post<Finding[]>(`${this.baseUrl}/backward/asthma`, patient);
  }

  cepProcess(symptoms: Symptom[]): Observable<Finding[]> {
    return this.http.post<Finding[]>(`${this.baseUrl}/cep/symptoms`, symptoms);
  }
}
