// src/app/backward-chat/backward-chat.component.ts
import { Component, OnInit } from '@angular/core';
import { Patient } from '../../core/models/patient.model';
import { Finding } from '../../core/models/finding.model';
import { DiagnosisService } from '../../core/services/diagnosis.service';
import { BackwardResponse } from '../../core/models/backward.model';
import { FormsModule } from '@angular/forms';
import { NgForOf, NgIf } from '@angular/common';

// @Component({
//   selector: 'app-backward-chat',// Proverite da li je ova putanja TAČNA u odnosu na vašu strukturu foldera:
//   templateUrl: './backward-chat.component.html', // Ostavite ovako ako su u istom folderu
//   styleUrls: ['./backward-chat.component.css']
// }


@Component({
  selector: 'app-backward-chat',
  standalone: true,
  templateUrl: './backward-chat.component.html',
  styleUrls: ['./backward-chat.component.css'],

  imports: [
    FormsModule,
    NgForOf,
    NgIf
  ]
})

export class BackwardChatComponent implements OnInit {

  // --- Stanje aplikacije ---
  patient: Patient;
  targetHypothesis: string | null = null;
  
  currentQuestion: string = '';
  // Vrednost koju šaljemo u Patient.symptoms ako je odgovor "DA"
  symptomCodeForPatient: string = ''; 
  
  confirmedFindings: Finding[] = [];
  isDiagnosisComplete: boolean = false;
  
  // Dostupne hipoteze za odabir (Moraju se podudarati sa DRL pravilima!)
  availableHypotheses = [
    { code: 'Asthma', name: 'Astma' },
    { code: 'ConfirmedAllergicRhinitis', name: 'Alergijski rinitis' },
    { code: 'ChronicAsthmaPattern', name: 'Hronična astma' },
    { code: 'AllergicAsthmaSyndrome', name: 'Kombinovani sindrom (Potrebna provera)' }
  ];

  constructor(private backwardService: DiagnosisService) {
    this.patient = this.initializePatient();
  }

  ngOnInit(): void {}

  private initializePatient(): Patient {
    return {
      id: 'P001',
      name: 'Test Pacijent',
      age: 30,
      symptomDuration: 0, 
      symptoms: [], // Koristimo string[]
      labResults: {}, // Koristimo Record<string, number>
      symptomDurations: {}, 
      symptomValues: {}, 
    };
  }

  // === METODE ZA KONTROLU TOKA ===

  /**
   * Pokreće Backward Chaining proces sa odabranom hipotezom.
   */
  startDiagnosis(): void {
    if (!this.targetHypothesis) {
      alert('Molimo odaberite bolest za proveru.');
      return;
    }
    // Resetovanje stanja
    this.patient = this.initializePatient();
    this.isDiagnosisComplete = false;
    this.confirmedFindings = [];
    this.askNextStep();
  }

  /**
   * Šalje trenutno stanje pacijenta na backend i dobija sledeći korak.
   */
  askNextStep(): void {
    if (!this.targetHypothesis) return;

    this.backwardService.getNextStep(this.patient, this.targetHypothesis)
      .subscribe({
        next: (response: BackwardResponse) => {
          this.handleBackendResponse(response);
        },
        error: (err: any) => {
          console.error('Backend error:', err);
          this.currentQuestion = 'Greška pri komunikaciji sa sistemom.';
          this.isDiagnosisComplete = true;
        }
      });
  }

  /**
   * Obrada odgovora sa servera.
   */
  handleBackendResponse(response: BackwardResponse): void {
    switch (response.status) {
      case 'ASK_QUESTION':
        this.currentQuestion = response.question!;
        this.symptomCodeForPatient = response.symptomCodeForPatient!;
        break;
      
      case 'DIAGNOSIS_CONFIRMED':
        this.confirmedFindings = response.findings || [];
        this.currentQuestion = `Potvrđena dijagnoza: ${this.targetHypothesis}!`;
        this.isDiagnosisComplete = true;
        break;

      case 'DIAGNOSIS_REJECTED':
        this.confirmedFindings = [];
        this.currentQuestion = `Dijagnoza ${this.targetHypothesis} je odbačena. ${response.message}`;
        this.isDiagnosisComplete = true;
        break;
      
      default:
        this.currentQuestion = `Nepoznati status: ${response.status}`;
        this.isDiagnosisComplete = true;
    }
  }

  /**
   * Odgovor korisnika je "DA". Dodaje simptom/rezultat i traži sledeći korak.
   */
  answerYes(): void {
    if (this.symptomCodeForPatient) {
      
      const symptomCode = this.symptomCodeForPatient.toLowerCase();

      // Logika za lab. nalaz (ako je CRP > 50)
      if (symptomCode.includes('crp')) {
          // Ako je odgovor DA, lab rezultat je zadovoljen (npr. vrednost 51)
          this.patient.labResults['CRP'] = 51; 
      } else if (!this.patient.symptoms.includes(symptomCode)) {
          // Ako je odgovor DA za simptom, dodajemo ga u listu
          this.patient.symptoms.push(symptomCode);
      }
      
      this.askNextStep();
    }
  }

  /**
   * Odgovor korisnika je "NE". Ne dodaje simptom, traži sledeći korak.
   */
  answerNo(): void {
    // Za odgovor NE, jednostavno nastavljamo. DRL će videti da simptom nedostaje.
    // Jedini izuzetak je složeni uslov (NoFeverOrFatigue) koji se u DRL-u proverava
    // odsustvom simptoma "fever" i "fatigue". Ako se NE odgovori na jedno od baznih pitanja,
    // to se automatski rešava u DRL logici.
    
    this.askNextStep();
  }

  // Pomoćna funkcija za prikaz trenutnih simptoma za debug
  get patientSymptomsList(): string {
    return this.patient.symptoms.join(', ');
  }
}