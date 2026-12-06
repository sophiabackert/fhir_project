package ips;
import org.hl7.fhir.r4.model.*;
import common.FhirSetup;

public class IpsPastIllness {

    public static Condition pneumonie(Reference patientRef) {
        Condition c = new Condition();
        c.setSubject(patientRef);
        c.setClinicalStatus(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-clinical", "resolved", "Resolved"));
        CodeableConcept code = FhirSetup.concept("http://snomed.info/sct", "314978007", "Postoperative pneumonia");
        code.setText("Postoperative Pneumonie nach TEP");
        c.setCode(code);
        c.setOnset(new DateTimeType("2024-03"));
        c.addNote().setText("Behandlung zunächst mit Ampicillin/Sulbactam, danach Levofloxacin.");
        FhirSetup.setText(c, "Postoperative Pneumonie nach TEP (2024-03), ausgeheilt");
        return c;
    }

    public static Condition zustandNachTep(Reference patientRef) {
        Condition c = new Condition();
        c.setSubject(patientRef);
        c.setClinicalStatus(FhirSetup.concept(
                "http://terminology.hl7.org/CodeSystem/condition-clinical", "inactive", "Inactive"));
        CodeableConcept code = FhirSetup.concept("http://snomed.info/sct", "763654002", "Hip joint prosthesis present (finding)");
        code.setText("Z. n. TEP linkes Hüftgelenk");
        c.setCode(code);
        c.addBodySite(FhirSetup.concept("http://snomed.info/sct", "362907004", "Left hip joint structure")); //linkes Hüftgelenk über bodySite
        c.setOnset(new DateTimeType("2024-03-01"));
        c.addNote().setText("Nach Sturz mit Schenkelhalsfraktur.");
        FhirSetup.setText(c, "Z. n. TEP linkes Hüftgelenk (2024-03-01) nach Sturz mit Schenkelhalsfraktur");
        return c;
    }

}
