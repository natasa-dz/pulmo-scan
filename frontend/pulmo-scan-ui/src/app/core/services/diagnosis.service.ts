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
    
    // **ISPRAVLJENA LOGIKA KONVERZIJE:**
    // 1. 'symptoms' je već string[] pa se šalje direktno.
    // 2. 'labResults' je Record<string, number> (plain JS object) i šalje se direktno.
    
    const patientData = {
      ...patient,
      // Nema potrebe za konverzijom Record u objekat, jer je to već slučaj!
      // Ako su simptomi Set (kao u mom predlogu), onda bi trebalo:
      // symptoms: Array.from(patient.symptoms),
      // Ali pošto je kod vas string[], šaljemo ga direktno.
    };
    
    return this.http.post<BackwardResponse>(
      `${this.baseUrl}/backward/next_step/${targetHypothesis}`, 
      patientData
    );
  }

}
