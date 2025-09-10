# pulmo-scan
---
## Projekat iz Sistema Baziranih na Znanju

### **Tema: Sistem za pomoć u medicinskoj dijagnostici respiratornih bolesti**

#### **1\. Uvod i motivacija**

Projektni zadatak je razvoj **ekspertnog sistema zasnovanog na pravilima** (rule-based expert system) za diferencijalnu dijagnozu respiratornih bolesti. Sistem pruža podršku lekarima u postavljanju brze i tačne dijagnoze, s obzirom na to da mnoge respiratorne bolesti (poput gripa, COVID-19, alergija, astme i upale pluća) dele slične simptome.

Za razliku od jednostavnih online alata, ovo rešenje će uključivati složeno rezonovanje , temporalnu logiku i integraciju događaja. Krajnji cilj je predložiti sledeće korake, kao što su dodatni testovi (npr. "uraditi RTG pluća" ili "preporuka za test na grip").

#### **2\. Metodologija rada i arhitektura sistema**

Sistem će se sastojati od tri ključne komponente: **Baze znanja**, **Mehanizma zaključivanja** i **Korisničkog interfejsa**. Mehanizam zaključivanja koristi kombinaciju tri tehnike rezonovanja: **Forward Chaining**, **Backward Chaining** i **Complex Event Processing (CEP)**.

##### **A. Detalji implementacije i šabloni (Templates)**

Baza znanja će se sastojati od pravila i šablona koji definišu ključne entitete:

* **Šablon: Pacijent**  
  * id: Jedinstveni identifikator  
  * godine: Starost  
  * pol: Muški/Ženski  
  * anamneza: Lista prethodnih bolesti  
  * simptomi: Lista unetih simptoma (npr. temperatura, kašalj)  
  * trajanje\_simptoma: Broj dana  
  * nalazi: Laboratorijski nalazi (npr. saturacija, CRP)  
* **Šablon: Simptom**  
  * naziv: kašalj, temperatura, umor itd.  
  * tip: respiratorni, opšti, specifični  
  * opis: suv, produktivan  
  * vrednost: Npr. 38.5 za temperaturu  
* **Šablon: Dijagnoza**  
  * naziv: Grip, COVID-19, Pneumonija, Astma  
  * povezani\_simptomi: Lista ključnih simptoma  
  * verovatnoća: Numerička vrednost od 0 do 1

##### **B. Forward Chaining (Zaključivanje unapred) \- Dva scenarija**

Forward chaining se koristi za prepoznavanje bolesti na osnovu unesenih simptoma.

**Scenario 1: Virusne infekcije (Grip, COVID-19)**

* **Dubina 1:** Početni unos: temperatura 38.5, suv kašalj, umor, traje 3 dana.  
  * **Pravilo:** IF temperatura \> 38 AND kašalj THEN moguća\_infekcija.  
* **Dubina 2:** Sužavanje dijagnoze na virusne bolesti.  
  * **Pravilo:** IF moguća\_infekcija AND umor AND trajanje\_simptoma \> 2 dana THEN sumnja\_na\_grip\_ili\_COVID-19.  
* **Dubina 3:** Specijalizacija na osnovu specifičnih simptoma.  
  * **Pravilo:** IF sumnja\_na\_grip\_ili\_COVID-19 AND gubitak\_čula\_mirisa THEN visoka\_verovatnoća\_COVID-19.

**Scenario 2: Opstruktivne bolesti (Astma)**

* **Dubina 1:** Početni unos: kratak dah, stezanje u grudima, piskanje.  
  * **Pravilo:** IF kratak\_dah AND stezanje\_u\_grudima THEN moguća\_opstruktivna\_bolest.  
* **Dubina 2:** Razlikovanje opstruktivnih bolesti.  
  * **Pravilo:** IF moguća\_opstruktivna\_bolest AND simptomi\_se\_javljaju\_periodično AND pogoršanje\_noću THEN povećana\_sumnja\_na\_astmu.  
* **Dubina 3:** Potvrda na osnovu dodatnih informacija.  
  * **Pravilo:** IF povećana\_sumnja\_na\_astmu AND anamneza\_porodične\_alergije THEN dijagnoza\_astma.

---

##### **C. Backward Chaining (Zaključivanje unazad) \- Dva scenarija**

Backward chaining se koristi za potvrđivanje hipoteze postavljenjem specifičnih pitanja pacijentu.

**Scenario 1: Potvrda Pneumonije**

* **Dubina 1:** Sistem "pretpostavlja" da pacijent ima pneumoniju.  
  * **Pitanje:** Da li pacijent ima bol u grudima?.  
* **Dubina 2:** Nakon pozitivnog odgovora, sistem traži dalje dokaze.  
  * **Pitanje:** Da li je kašalj produktivan i koliko traje temperatura?  
  * **Pravilo:** IF bol\_u\_grudima AND kašalj\_produktivan AND temperatura\_traje\_duže\_od\_4\_dana THEN snažna\_sumnja\_na\_pneumoniju.  
* **Dubina 3:** Potvrda laboratorijskim nalazima.  
  * **Pitanje:** Da li imate rezultate CRP vrednosti?  
  * **Pravilo:** IF snažna\_sumnja\_na\_pneumoniju AND CRP\_vrednost \> 50 THEN potvrđena\_bakterijska\_pneumonija. Sistem zatim preporučuje RTG pluća.

**Scenario 2: Potvrda Alergijskog rinitisa**

* **Dubina 1:** Sistem postavlja hipotezu: Alergijski rinitis.  
  * **Pitanje:** Da li imate curenje iz nosa, kijanje i svrab u očima?  
* **Dubina 2:** Provera vremenske povezanosti.  
  * **Pitanje:** Da li se simptomi javljaju sezonski ili u kontaktu sa polenom?  
  * **Pravilo:** IF simptomi\_alergije AND sezonsko\_javljanje THEN sumnja\_na\_alergijski\_rinitis.  
* **Dubina 3:** Isključivanje drugih dijagnoza.  
  * **Pitanje:** Da li imate temperaturu ili opšti umor? (Simptomi koji nisu tipični za alergije).  
  * **Pravilo:** IF sumnja\_na\_alergijski\_rinitis AND NE temperatura AND NE umor THEN potvrđena\_dijagnoza\_alergijski\_rinitis.

---

##### **D. Complex Event Processing (CEP) \- Dva scenarija**

CEP se koristi za analizu toka događaja i prepoznavanje promena stanja u realnom vremenu.

**Scenario 1: Pogoršanje stanja**

* **Dubina 1:** Pacijent unosi osnovne simptome.  
  * **Događaj:** Pacijent\_unosi\_kašalj\_i\_temperaturu.  
* **Dubina 2:** Sistem prepoznaje pogoršanje.  
  * **Događaj:** Novi simptom se javio (kratkoća daha) u\_poslednjih\_48h.  
  * **Pravilo:** IF kašalj \+ temperatura \+ pojava\_kratkoće\_daha\_u\_poslednjih\_48h THEN ažuriraj\_dijagnozu\_na\_pneumoniju.  
* **Dubina 3:** Prepoznavanje kritičnog trenda.  
  * **CEP Šablon:** FOLLOWED BY (temperatura\_raste\_u\_poslednjih\_48h, saturacija\_pada\_ispod\_95%, pacijent\_se\_žali\_na\_jaku\_bol\_u\_grudima).  
  * **Akcija:** Ako se ovaj obrazac prepozna, sistem aktivira alarm i daje **hitnu preporuku za hospitalizaciju**.

**Scenario 2: Prepoznavanje Hronične bolesti**

* **Dubina 1:** Pacijent unosi simptome u dužem vremenskom periodu.  
  * **Događaj:** Pacijent\_unosi\_suvi\_kašalj\_u\_januaru.  
  * **Događaj:** Pacijent\_unosi\_suvi\_kašalj\_u\_februaru.  
* **Dubina 2:** Praćenje učestalosti i periodičnosti.  
  * **Događaj:** Događaj\_ponavljanja\_kašlja\_u\_poslednja\_3\_meseca AND NE\_temperatura.  
  * **Pravilo:** IF Događaj\_ponavljanja\_kašlja AND trajanje\_preko\_2\_meseca THEN sumnja\_na\_hroničnu\_bolest.  
* **Dubina 3:** Korelacija sa spoljnim faktorima.  
  * **CEP Šablon:** FOLLOWED BY (simptomi\_astme, prisustvo\_u\_zoni\_visoke\_koncentracije\_polena, simptomi\_se\_pogoršavaju).  
  * **Akcija:** Sistem prepoznaje vezu između spoljnih uslova i simptoma, i postavlja dijagnozu sezonska astma i predlaže lekove za kontrolu simptoma.

---

#### **3\. Izlaz i preporuke**

Kao izlaz, sistem će generisati listu mogućih dijagnoza sa pripadajućim verovatnoćama. Na primer, izlaz može biti:

* COVID-19 (verovatnoća: 70%)  
* Grip (verovatnoća: 25%)  
* Pneumonija (verovatnoća: 5%) Sistem će takođe pružiti konkretne preporuke za naredne korake, kao što su:  
* Uraditi RTG pluća.  
* Preporuka za test na grip.  
* Provera CRP vrednosti i kompletne krvne slike.

#### Studenti: SV-14/2021 Nataša Džudžar i SV-36/2021 Isidora Aleksić

