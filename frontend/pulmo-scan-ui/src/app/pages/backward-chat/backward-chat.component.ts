// src/app/backward-chat/backward-chat.component.ts
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { Patient } from '../../core/models/patient.model';
import { Finding } from '../../core/models/finding.model';
import { DiagnosisService } from '../../core/services/diagnosis.service';
import { BackwardResponse } from '../../core/models/backward.model';
import { FormsModule } from '@angular/forms';
import { NgForOf, NgIf } from '@angular/common';

@Component({
  selector: 'app-backward-chat',
  standalone: true,
  templateUrl: './backward-chat.component.html',
  styleUrls: ['./backward-chat.component.css'],
  imports: [FormsModule, NgForOf, NgIf]
})
export class BackwardChatComponent implements OnInit {

  // --- Application State ---
  patient: Patient;
  targetHypothesis: string | null = null;

  // NEW: List of hypotheses to check (for flow control)
  candidateHypotheses: string[] = [];
  rejectedHypothesesLog: { code: string, reason: string }[] = [];

  currentQuestion: string = '';
  symptomCodeForPatient: string = '';

  confirmedFindings: Finding[] = [];
  isDiagnosisComplete: boolean = false;

  // Available Hypotheses (Translated names)
  availableHypotheses = [
    { code: 'Asthma', name: 'Asthma' },
    { code: 'ConfirmedAllergicRhinitis', name: 'Allergic Rhinitis' },
    { code: 'ChronicAsthmaPattern', name: 'Chronic Asthma Pattern' },
  ];

  // Ubacujemo ChangeDetectorRef
  constructor(private backwardService: DiagnosisService, private cd: ChangeDetectorRef) {
    this.patient = this.initializePatient();
  }

  ngOnInit(): void {
    this.resetState();
  }

  private initializePatient(): Patient {
    return {
      id: 'P001',
      name: 'Test Patient',
      age: 30,
      symptomDuration: 0,
      symptoms: [],
      negatedSymptoms: [],
      labResults: {},
      symptomDurations: {},
      symptomValues: {},
      crpValue: 0,
    };
  }

  resetState(): void {
    this.patient = this.initializePatient();
    this.targetHypothesis = null;
    this.candidateHypotheses = [];
    this.rejectedHypothesesLog = [];
    this.isDiagnosisComplete = false;
    this.confirmedFindings = [];
    this.currentQuestion = 'Please select a disease to check (target hypothesis).';
  }

  /**
   * Starts the Backward Chaining process with the selected hypothesis.
   */
  startDiagnosis(): void {
    if (!this.targetHypothesis) {
      alert('Please select a disease to check.');
      return;
    }

    // 1. Reset state
    this.patient = this.initializePatient();
    this.isDiagnosisComplete = false;
    this.confirmedFindings = [];
    this.rejectedHypothesesLog = [];
    this.symptomCodeForPatient = '';

    // 2. Initialize candidates...
    const initialHypotheses = this.availableHypotheses.map(h => h.code);
    this.candidateHypotheses = [this.targetHypothesis].concat(
      initialHypotheses.filter(h => h !== this.targetHypothesis)
    );

    // 3. Postavlja stanje za prikaz
    this.currentQuestion = 'Requesting the first question from the system...';

    // Forsirano renderovanje: Osiguravamo da se kontrolna tabla sakrije.
    this.cd.detectChanges();

    // 4. Pokreće komunikaciju sa backendom
    this.askNextStep();
  }

  /**
   * Sends the current patient state to the backend and gets the next step.
   */
  askNextStep(): void {
    if (!this.targetHypothesis) {
      this.handleAllHypothesesRejected();
      return;
    }

    // Show "processing" state during API call
    if (!this.currentQuestion.includes('Requesting the first question')) {
      this.currentQuestion = 'System is processing the answer...';
    }

    this.backwardService.getNextStep(this.patient, this.targetHypothesis)
      .subscribe({
        next: (response: BackwardResponse) => {
          this.handleBackendResponse(response);
        },
        error: (err: any) => {
          console.error('Backend error:', err);
          this.currentQuestion = 'Error communicating with the system.';
          this.isDiagnosisComplete = true;
        }
      });
  }

  /**
   * Handles the server response and implements the hypothesis switching logic.
   */
  handleBackendResponse(response: BackwardResponse): void {
    switch (response.status) {
      case 'ASK_QUESTION':
        this.currentQuestion = response.question!;
        this.symptomCodeForPatient = response.symptomCodeForPatient!;
        this.cd.detectChanges();
        break;

      case 'DIAGNOSIS_CONFIRMED':
        this.confirmedFindings = response.findings || [];
        this.currentQuestion = `✅ Diagnosis Confirmed: ${this.targetHypothesis}!`;
        this.isDiagnosisComplete = true;
        break;

      case 'DIAGNOSIS_REJECTED':
        const rejectedCode = this.targetHypothesis!;
        this.rejectedHypothesesLog.push({ code: rejectedCode, reason: response.message || 'Insufficient base conditions.' });
        this.candidateHypotheses = this.candidateHypotheses.filter(h => h !== rejectedCode);

        if (this.candidateHypotheses.length > 0) {
          this.targetHypothesis = this.candidateHypotheses[0];
          this.currentQuestion = `❌ Hypothesis ${rejectedCode} rejected. Switching to candidate: ${this.targetHypothesis}...`;

          this.patient.negatedSymptoms = [];

          setTimeout(() => this.askNextStep(), 1500);
        } else {
          this.handleAllHypothesesRejected();
        }
        break;

      default:
        this.currentQuestion = `Unknown status: ${response.status}`;
        this.isDiagnosisComplete = true;
    }
  }

  handleAllHypothesesRejected(): void {
    this.targetHypothesis = null;
    this.currentQuestion = `Diagnostic process finished. None of the selected hypotheses were confirmed.`;
    this.isDiagnosisComplete = true;
  }

  /**
   * User answers "YES".
   */
  answerYes(): void {
    if (this.symptomCodeForPatient && this.currentQuestion && this.currentQuestion.includes('?')) {
      const symptomCode = this.symptomCodeForPatient.toLowerCase();

      if (symptomCode.includes('crp')) {
        this.patient.labResults['CRP'] = 51;
      }
      else if (!this.patient.symptoms.includes(symptomCode)) {
        this.patient.symptoms.push(symptomCode);
        this.patient.negatedSymptoms = this.patient.negatedSymptoms?.filter(s => s !== symptomCode) || [];
      }

      this.askNextStep();
    } else {
      console.warn('Cannot answer YES: No valid question is currently displayed. Re-requesting next step.');
      this.askNextStep();
    }
  }

  /**
   * User answers "NO".
   */
  answerNo(): void {
    if (this.symptomCodeForPatient && this.currentQuestion && this.currentQuestion.includes('?')) {
      const symptomCode = this.symptomCodeForPatient.toLowerCase();

      if (!this.patient.negatedSymptoms) {
        this.patient.negatedSymptoms = [];
      }
      if (!this.patient.negatedSymptoms.includes(symptomCode)) {
        this.patient.negatedSymptoms.push(symptomCode);
      }
    } else {
      console.warn('Cannot answer NO: No valid question is currently displayed. Re-requesting next step.');
    }

    this.askNextStep();
  }

  // Helper functions for debug view
  get patientSymptomsList(): string {
    return this.patient.symptoms.join(', ');
  }

  get patientNegatedSymptomsList(): string {
    return this.patient.negatedSymptoms?.join(', ') || 'N/A';
  }
}
