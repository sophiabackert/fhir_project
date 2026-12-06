package ips;
import org.hl7.fhir.r4.model.*;
import common.FhirSetup;

public class IpsImmunization {
    private static final String SCT = "http://snomed.info/sct";
    private static final String ACT = "http://www.whocc.no/atc";

    public static Immunization influenza(Reference patientRef) {
        Immunization i = new Immunization();
        i.setStatus(Immunization.ImmunizationStatus.COMPLETED);
        i.setPatient(patientRef);

        CodeableConcept vaccine = FhirSetup.concept(ACT, "J07BB", "Influenza vaccines");
        vaccine.setText("Influenza-Hochdosis-Impfstoff, Saison 2026/2027");
        i.setVaccineCode(vaccine);

        i.setOccurrence(new DateTimeType("2026-10-14"));
        i.setLotNumber("FLU2026-0815");

        Immunization.ImmunizationProtocolAppliedComponent p = i.addProtocolApplied();
        p.setSeries("Saison 2026/2027");
        p.addTargetDisease(FhirSetup.concept(SCT, "6142004", "Influenza (disorder)"));
        // Dosisnummer in der Aufgabe nicht angegeben -> als unbekannt kennzeichnen
        PositiveIntType dose = new PositiveIntType();
        dose.addExtension(new Extension(
                "http://hl7.org/fhir/StructureDefinition/data-absent-reason",
                new CodeType("unknown")));
        p.setDoseNumber(dose);

        FhirSetup.setText(i, "Influenza-Hochdosis-Impfstoff, Saison 2026/2027, am 14.10.2026, Charge FLU2026-0815");
        return i;
    }

    public static Immunization pneumokokken(Reference patientRef) {
        Immunization i = new Immunization();
        i.setStatus(Immunization.ImmunizationStatus.COMPLETED);
        i.setPatient(patientRef);

        CodeableConcept vaccine = FhirSetup.concept(ACT, "J07AL", "Pneumococcal vaccines");
        vaccine.setText("Pneumokokken-Konjugatimpfstoff PCV20");
        i.setVaccineCode(vaccine);

        i.setOccurrence(new DateTimeType("2024-05-22"));
        i.setLotNumber("PNE2024-4711");

        Immunization.ImmunizationProtocolAppliedComponent p = i.addProtocolApplied();
        p.setSeries("Einmalimpfung");
        p.addTargetDisease(FhirSetup.concept(SCT, "16814004", "Pneumococcal infectious disease (disorder)"));
        p.setDoseNumber(new PositiveIntType(1));
        p.setSeriesDoses(new PositiveIntType(1));

        FhirSetup.setText(i, "Pneumokokken-Konjugatimpfstoff PCV20, am 22.05.2024, Charge PNE2024-4711, einmalige Impfung");
        return i;
    }
}
