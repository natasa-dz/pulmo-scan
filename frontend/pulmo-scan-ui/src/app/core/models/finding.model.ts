import {Patient} from './patient.model';

export interface Finding {
  type: string;
  patient?: Patient;
  finalDiagnosis?: boolean;

}
