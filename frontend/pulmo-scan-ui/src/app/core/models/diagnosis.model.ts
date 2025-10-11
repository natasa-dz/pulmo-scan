export interface Diagnosis {
  name: string;
  probability: number;
  recommendedActions: string[];
  notes?: string;
}
