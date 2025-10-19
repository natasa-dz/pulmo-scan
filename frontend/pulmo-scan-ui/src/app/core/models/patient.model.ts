export interface Patient {
  id?: string;
  name: string;
  age: number;
  symptomDuration: number;
  
  // Potvrđeni simptomi (DA)
  symptoms: string[]; 
  
  // NOVO: Simptomi za koje je eksplicitno rečeno NE (Frontendu treba za prenos na Backend)
  negatedSymptoms?: string[]; 
  
  // Lab. rezultati
  labResults: Record<string, number>; 

  symptomDurations?: Record<string, number>;
  symptomValues?: Record<string, number>;
  crpValue?: number;
}