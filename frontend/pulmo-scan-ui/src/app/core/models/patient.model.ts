export interface Patient {
  id?: string;
  name: string;
  age: number;
  symptomDuration: number;
  symptoms: string[];
  labResults: Record<string, number>;

  symptomDurations?: Record<string, number>;
  symptomValues?: Record<string, number>;
  crpValue?: number;
}
