import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environment/environment';
import { Finding} from '../models/finding.model';
import {Patient} from '../models/patient.model';
import {Symptom} from '../models/symptom.model';
import { BackwardResponse } from '../models/backward.model';

@Injectable({ providedIn: 'root' })
export class DiagnosisService {
  private http = inject(HttpClient);
  private baseUrl = environment.api;

  forwardDiagnosis(patient: Patient): Observable<Finding[]> {
    return this.http.post<Finding[]>(`${this.baseUrl}/forward/asthma`, patient);
  }

  cepProcess(symptoms: Symptom[]): Observable<Finding[]> {
    return this.http.post<Finding[]>(`${this.baseUrl}/cep/symptoms`, symptoms);
  }

  public getNextStep(patient: Patient, targetHypothesis: string): Observable<BackwardResponse> {
    const patientData = {
      ...patient,
    };
    
    return this.http.post<BackwardResponse>(
      `${this.baseUrl}/backward/next_step/${targetHypothesis}`, 
      patientData
    );
  }

}
