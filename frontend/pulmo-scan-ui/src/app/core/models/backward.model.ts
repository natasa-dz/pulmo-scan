import { Finding } from "./finding.model";

export interface BackwardResponse {
  status: 'ASK_QUESTION' | 'DIAGNOSIS_CONFIRMED' | 'DIAGNOSIS_REJECTED';
  question?: string; 
  symptomCodeForPatient?: string;
  findings?: Finding[];
  message?: string;
}