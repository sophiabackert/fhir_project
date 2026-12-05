package ips;

import org.hl7.fhir.r4.model.*;
import common.FhirSetup;


public class IpsAllergies {

    private static final String SCT = "http://snomed.info/sct";
    private static final String CLINICAL = "http://terminology.hl7.org/CodeSystem/allergyintolerance-clinical";
    private static final String VERIFICATION = "http://terminology.hl7.org/CodeSystem/allergyintolerance-verification";

    private static CodeableConcept concept(String system, String code, String display, String text) {
        CodeableConcept cc = FhirSetup.concept(system, code, display);
        cc.setText(text);
        return cc;
    }

    public static AllergyIntolerance gluten(Reference patientRef) {
        AllergyIntolerance a = new AllergyIntolerance();
        a.setPatient(patientRef);
        a.setClinicalStatus(FhirSetup.concept(CLINICAL, "active", "Active"));
        a.addCategory(AllergyIntolerance.AllergyIntoleranceCategory.FOOD);
        a.setCode(concept(SCT, "89811004", "Gluten (substance)", "Gluten"));
        a.addNote().setText("Keine weiteren Informationen bekannt.");
        FhirSetup.setText(a, "Gluten (keine weiteren Informationen bekannt)");
        return a;
    }

    public static AllergyIntolerance pistazien(Reference patientRef) {
        AllergyIntolerance a = new AllergyIntolerance();
        a.setPatient(patientRef);
        a.setClinicalStatus(FhirSetup.concept(CLINICAL, "active", "Active"));
        a.addCategory(AllergyIntolerance.AllergyIntoleranceCategory.FOOD);
        a.setCode(concept(SCT, "227512001", "Pistachio nut (substance)", "Pistazien"));
        a.addNote().setText("Keine weiteren Informationen bekannt.");
        FhirSetup.setText(a, "Pistazien (keine weiteren Informationen bekannt)");
        return a;
    }

    public static AllergyIntolerance penicillin(Reference patientRef) {
        AllergyIntolerance a = new AllergyIntolerance();
        a.setPatient(patientRef);
        a.setClinicalStatus(FhirSetup.concept(CLINICAL, "active", "Active"));
        a.setVerificationStatus(FhirSetup.concept(VERIFICATION, "unconfirmed", "Unconfirmed"));
        a.setType(AllergyIntolerance.AllergyIntoleranceType.ALLERGY);
        a.addCategory(AllergyIntolerance.AllergyIntoleranceCategory.MEDICATION);
        a.setCriticality(AllergyIntolerance.AllergyIntoleranceCriticality.LOW);
        a.setCode(concept(SCT, "764146007", "Substance with penicillin structure (substance)", "Penicillin (vermutete Allergie)"));
        a.setOnset(new DateTimeType("2024-03"));

        AllergyIntolerance.AllergyIntoleranceReactionComponent r = a.addReaction();
        r.setSubstance(concept("http://www.whocc.no/atc", "J01CR01",
                "ampicillin and beta-lactamase inhibitor", "Ampicillin/Sulbactam i.v."));
        r.addManifestation(concept(SCT, "278528006", "Facial swelling (finding)", "Schwellung im Gesicht (Lippen, Augenlider)"));
        r.addManifestation(concept(SCT, "1264021005", "Eruption of skin of face (disorder)", "Juckender Ausschlag an Gesicht und Hals"));
        r.setSeverity(AllergyIntolerance.AllergyIntoleranceSeverity.MODERATE);
        r.setOnsetElement(new DateTimeType("2024-03"));
        r.setDescription("Reaktion am 2. Behandlungstag der i.v.-Therapie");

        a.addNote().setText("Aufgetreten unter Ampicillin/Sulbactam i.v. zur Behandlung der postoperativen "
                + "Pneumonie nach TEP. Keine Atemnot, kein Kreislaufabfall, keine Anaphylaxie. "
                + "Weiterbehandlung der Pneumonie mit Levofloxacin.");
        FhirSetup.setText(a, "Vermutete Penicillin-Allergie (unbestätigt), 2024-03: Gesichtsschwellung und "
                + "juckender Ausschlag unter Ampicillin/Sulbactam; keine Anaphylaxie");
        return a;
    }
}
