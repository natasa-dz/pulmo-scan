import { Finding } from "./finding.model";

export interface BackwardResponse {
  status: 'ASK_QUESTION' | 'DIAGNOSIS_CONFIRMED' | 'DIAGNOSIS_REJECTED';
  question?: string; // Pitanje za korisnika (ako je status ASK_QUESTION)
  symptomCodeForPatient?: string; // Kod simptoma za dodavanje u Patient (ako je odgovor DA)
  findings?: Finding[]; // Potvrđene dijagnoze (ako je status DIAGNOSIS_CONFIRMED)
  message?: string; // Poruka (ako je status REJECTED)
}