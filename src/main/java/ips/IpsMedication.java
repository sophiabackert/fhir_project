package ips;
import org.hl7.fhir.r4.model.*;
import common.FhirSetup;

public class IpsMedication {
    private static final String UCUM = "http://unitsofmeasure.org";
    private static final String SCT = "http://snomed.info/sct";

    // ---------- Medication (Wirkstoff + Stärke + Darreichungsform) ----------

    private static Medication medication(CodeableConcept code, double mg, String text) {
        Medication m = new Medication();
        m.setCode(code);
        m.setForm(FhirSetup.concept(SCT, "46992007", "Pill (basic dose form)"));   // Tablette
        Medication.MedicationIngredientComponent ing = m.addIngredient();
        ing.setItem(code);
        ing.setStrength(new Ratio()
                .setNumerator(new Quantity().setValue(mg).setUnit("mg").setSystem(UCUM).setCode("mg"))
                .setDenominator(new Quantity().setValue(1).setUnit("Tablette")));
        FhirSetup.setText(m, text);
        return m;
    }

    public static Medication ass() {
        CodeableConcept c = FhirSetup.concept(SCT, "387458008", "Aspirin (substance)");
        c.setText("ASS 100 mg Tablette");
        return medication(c, 100, "ASS 100 mg Tablette");
    }

    public static Medication ramipril() {
        CodeableConcept c = FhirSetup.concept(SCT, "386872004", "Ramipril (substance)");
        c.setText("Ramipril 5 mg Tablette");
        return medication(c, 5, "Ramipril 5 mg Tablette");
    }

    public static Medication metformin() {
        CodeableConcept c = FhirSetup.concept(SCT, "372567009", "Metformin (substance)");
        c.setText("Metformin 500 mg Tablette");
        return medication(c, 500, "Metformin 500 mg Tablette");
    }

    // ---------- Dosierung ----------

    /** Eine Einnahme pro Tag zu einer Tageszeit. */
    private static Dosage dosage(int seq, String text, Timing.EventTiming when) {
        Dosage d = new Dosage();
        d.setSequence(seq);
        d.setText(text);
        d.getTiming().getRepeat()
                .setFrequency(1)
                .setPeriod(1)
                .setPeriodUnit(Timing.UnitsOfTime.D)
                .addWhen(when);
        d.addDoseAndRate().setDose(new Quantity().setValue(1).setUnit("Tablette"));
        return d;
    }

    // ---------- MedicationStatement ----------

    private static MedicationStatement statement(Reference medRef, Reference patientRef, String text) {
        MedicationStatement s = new MedicationStatement();
        s.setStatus(MedicationStatement.MedicationStatementStatus.ACTIVE);
        s.setMedication(medRef);
        s.setSubject(patientRef);
        s.setDateAssertedElement(new DateTimeType("2026-10-01"));
        DateTimeType eff = new DateTimeType();   // kein Wert
        eff.addExtension(new Extension(
                "http://hl7.org/fhir/StructureDefinition/data-absent-reason",
                new CodeType("unknown")));
        s.setEffective(eff);
        s.addNote().setText("Quelle: Medikationsplan des Hausarztes, Stand 2026-10-01");
        FhirSetup.setText(s, text);
        return s;
    }

    public static MedicationStatement assStatement(Reference medRef, Reference patientRef) {
        MedicationStatement s = statement(medRef, patientRef, "ASS 100 mg, 1-0-0");
        s.addDosage(dosage(1, "1-0-0: 1 Tablette morgens", Timing.EventTiming.MORN));
        return s;
    }

    public static MedicationStatement ramiprilStatement(Reference medRef, Reference patientRef) {
        MedicationStatement s = statement(medRef, patientRef, "Ramipril 5 mg, 1-0-0");
        s.addDosage(dosage(1, "1-0-0: 1 Tablette morgens", Timing.EventTiming.MORN));
        return s;
    }

    public static MedicationStatement metforminStatement(Reference medRef, Reference patientRef) {
        MedicationStatement s = statement(medRef, patientRef, "Metformin 500 mg, 1-0-1 zu den Mahlzeiten");
        s.addDosage(dosage(1, "1-0-1: 1 Tablette morgens zum Frühstück", Timing.EventTiming.CM));
        s.addDosage(dosage(2, "1-0-1: 1 Tablette abends zum Abendessen", Timing.EventTiming.CV));
        return s;
    }
}
