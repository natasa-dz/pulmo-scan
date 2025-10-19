import { Component } from '@angular/core';
import { DiagnosisService } from '../../core/services/diagnosis.service';
import {Patient} from '../../core/models/patient.model';
import {Finding} from '../../core/models/finding.model';
import {FormsModule} from '@angular/forms';
import {NgForOf, NgIf} from '@angular/common';
import {Symptom} from '../../core/models/symptom.model';


@Component({
  selector: 'app-diagnosis',
  standalone: true,
  templateUrl: './diagnosis.component.html',
  styleUrls: ['./diagnosis.component.css'],

  imports: [
    FormsModule,
    NgForOf,
    NgIf
  ]
})
export class DiagnosisComponent {
  patient: Patient = {
    id :'POO1',
    name: '',
    age: 0,
    symptomDuration: 0,
    symptoms: [],
    labResults: {},
    crpValue: 0
  };

  allSymptoms: string[] = [
    'dry cough',
    'cough >8 weeks',
    'runny nose',
    'wheezing',
    'mild wheezing',
    'itchy eyes',
    'shortness of breath',
    'periodic symptoms',
    'family allergy history',
    'pollen exposure',
    'sneezing',
    'seasonal occurrence',
    'worse at night',
    'chest tightness',
    'watery eyes',
    'sleep disturbance',
    'fever',
    'fatigue'
  ];


  typeDisplayMap: Record<string,string> = {
    "ObstructiveDisease": "Obstructive disease",
    "AllergicBase": "Allergic base reaction",
    "AsthmaSuspicion": "Asthma suspicion",
    "SeasonalAllergySuspicion": "Seasonal allergy suspicion",
    "MixedSuspicion": "Mixed respiratory-allergic suspicion",
    "Asthma": "Asthma confirmed",
    "AllergicRhinitis": "Confirmed allergic rhinitis",
    "SevereMixedChronic": "Severe mixed chronic condition"
  };



  currentSymptom: Symptom = { name: '', severity: 'mild' };
  forwardFindings: Finding[] = [];
  backwardFindings: Finding[] = [];
  cepFindings: Finding[] = [];

  constructor(private diagnosisService: DiagnosisService) {}

  addSymptom() {
    if (this.currentSymptom.name) {
      this.patient.symptoms.push(this.currentSymptom.name.toLowerCase());
      this.currentSymptom = { name: '', severity: 'mild' };
    }
  }

  runForward() {
    this.diagnosisService.forwardDiagnosis(this.patient).subscribe(res => {
      console.log("Forward response:", res);
      this.forwardFindings = [...res];
    });
  }

  // runBackward() {
  //   this.diagnosisService.backwardDiagnosis(this.patient).subscribe(res => {
  //     console.log("Patient: ", this.patient)
  //     this.backwardFindings = [...res];
  //   });
  // }

  goToBackward(){
    
  }

  runCEP() {
    const symptomObjects: Symptom[] = this.patient.symptoms.map(s => ({
      name: s,
      severity: 'mild',
      timestamp: new Date().toISOString()
    }));

    this.diagnosisService.cepProcess(symptomObjects).subscribe(res => {
      this.cepFindings = res;
    });
  }
}
