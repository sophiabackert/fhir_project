package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.*;

public class IpsProblems {

    private static final String SNOMED = "http://snomed.info/sct";
    private static final String DAR_URL = "http://hl7.org/fhir/StructureDefinition/data-absent-reason";

    /** Section Problem (Pflicht-Section der IPS) */
    public static void addSection(IpsDocument doc, Composition composition, Reference patientRef) {
        Composition.SectionComponent section = composition.addSection();
        section.setTitle("Aktuelle Probleme");
        section.setCode(FhirSetup.concept("http://loinc.org", "11450-4", "Problem list - Reported"));
        section.setText(FhirSetup.narrative(
                "<ul>"
                        + "<li>3-Gefäß-KHK, bekannt seit 2019 (Koronarangiographie), befundet und therapiert seit 01.02.2026, "
                        + "Schweregrad mild</li>"
                        + "<li>Demenz bei Alzheimer-Krankheit, seit 2020</li>"
                        + "</ul>"));

        section.addEntry(doc.add(buildKhk(patientRef), "Condition-uv-ips", "3-Gefäß-KHK"));
        section.addEntry(doc.add(buildAlzheimer(patientRef), "Condition-uv-ips", "Demenz bei Alzheimer-Krankheit"));
    }

    private static Condition buildKhk(Reference patientRef) {
        Condition c = new Condition();
        c.setClinicalStatus(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-clinical", "active", "Active"));
        c.setVerificationStatus(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-ver-status", "confirmed", "Confirmed"));
        c.addCategory(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-category", "problem-list-item", "Problem List Item"));
        c.setSeverity(FhirSetup.concept(SNOMED, "255604002", "Mild"));

        c.setCode(FhirSetup.concept(SNOMED, "233817007", "Triple vessel disease of the heart"));
        c.getCode().setText("3-Gefäß-KHK");

        c.setSubject(patientRef);
        c.setOnset(new DateTimeType("2019-06-12"));
        // "befundet am 2026-02-01" -> Datum der Feststellung
        c.addExtension(new Extension(
                "http://hl7.org/fhir/StructureDefinition/condition-assertedDate",
                new DateTimeType("2026-02-01")));
        c.addNote().setText("gut medikamentös therapierbar");

        //Befunder ist nicht namentlich bekannt
        c.getAsserter().setDisplay("Befunder (Name unbekannt)")
                .addExtension(new Extension(
                    DAR_URL,
                    new CodeType("unknown")
                ));

        FhirSetup.setText(c, "3-Gefäß-KHK, aktiv, bestätigt. Seit 12.06.2019, erneut befundet/therapiert am 01.02.2026, "
                + "Schweregrad: mild (subjektive Einschätzung des Befunders, gut medikamentös therapierbar). "
                + "Befunder: unbekannt.");
        return c;
    }

    private static Condition buildAlzheimer(Reference patientRef) {
        Condition c = new Condition();
        c.setClinicalStatus(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-clinical", "active", "Active"));
        c.setVerificationStatus(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-ver-status", "confirmed", "Confirmed"));
        c.addCategory(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-category",  "problem-list-item", "Problem List Item"));
        c.setCode(FhirSetup.concept(SNOMED, "26929004", "Alzheimer's disease"));
        c.getCode().setText("Demenz bei Alzheimer-Krankheit");
        c.setSubject(patientRef);
        c.addExtension(new Extension(
                "http://hl7.org/fhir/StructureDefinition/condition-assertedDate",
                new DateTimeType("2020")));
        c.getAsserter().setDisplay("Befunder (Name unbekannt)")
                .addExtension(new Extension(
                DAR_URL, new CodeType("unknown")));

        FhirSetup.setText(c, "Demenz bei Alzheimer-Krankheit, "
                + "2020 festgestellt, "
                + "Befunder: unbekannt.");

        return c;
    }
}