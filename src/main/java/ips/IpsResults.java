package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.*;

public class IpsResults {

    private static final String DAR_URL = "http://hl7.org/fhir/StructureDefinition/data-absent-reason";
    private static final String LOINC = "http://loinc.org";

    /** Section Results (Laborergebnisse)*/
    public static void addSection(IpsDocument doc, Composition composition, Reference patientRef) {
        Composition.SectionComponent section = composition.addSection();
        section.setTitle("Laborergebnisse");
        section.setCode(FhirSetup.concept(LOINC, "30954-2", "Relevant diagnostic tests/laboratory data Note"));
        section.setText(FhirSetup.narrative(
                "<table>"
                        + "<thead><tr><th>Untersuchung</th><th>Datum</th><th>Wert</th>"
                        + "<th>Referenzbereich</th><th>Bewertung</th></tr></thead>"
                        + "<tbody><tr>"
                        + "<td>eGFR (CKD-EPI, aus Kreatinin im Blut)</td>"
                        + "<td>08.10.2026</td>"
                        + "<td>58 mL/min/1,73 m^2</td>"
                        + "<td>&gt; 60 mL/min/1,73 m^2</td>"
                        + "<td>leicht erniedrigt</td>"
                        + "</tr></tbody>"
                        + "</table>"));
        section.addEntry(doc.add(buildEgfr(patientRef), "Observation-results-laboratory-pathology-uv-ips", "eGFR Results"));
    }

    private static Observation buildEgfr(Reference patientRef) {
        Observation o = new Observation();
        o.addCategory(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/observation-category", "laboratory", "Laboratory"));
        o.setStatus(Observation.ObservationStatus.FINAL);
        o.setCode(FhirSetup.concept(LOINC,
                "62238-1", "Glomerular filtration rate [Volume Rate/Area] in Serum, Plasma or Blood by Creatinine-based formula (CKD-EPI)/1.73 sq M"));
        o.getCode().setText("eGFR (CKD-EPI)");
        o.setSubject(patientRef);
        o.setEffective(new DateTimeType("2026-10-08"));
        o.setValue(new Quantity()
                .setValue(58)
                .setUnit("mL/min/{1.73_m2}")
                .setSystem("http://unitsofmeasure.org")
                .setCode("mL/min/{1.73_m2}"));
        o.addReferenceRange()
                .setLow(new Quantity()
                        .setValue(60)
                        .setUnit("mL/min/{1.73_m2}")
                        .setSystem("http://unitsofmeasure.org")
                        .setCode("mL/min/{1.73_m2}"))
                .setText("> 60 mL/min/1.73m^2");
        o.addInterpretation(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation",
                "L", "Low"));
        o.getInterpretationFirstRep().setText("leicht erniedrigt");
        o.addPerformer().setDisplay("Labor (Name unbekannt)")
                        .addExtension(new Extension(
                                DAR_URL,
                                new CodeType("unknown")
                        ));
        o.addNote().setText("Berechnet nach CKD-EPI-Formel aus dem Kreatinin im Blut; Kreatininwert nicht bekannt.");
        FhirSetup.setText(o, "eGFR 58 mL/min/1,73 m^2 (08.10.2026), Referenz > 60, leicht erniedrigt.");
        return o;
    }
}
