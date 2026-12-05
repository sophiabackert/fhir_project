package ersteschritte;

import common.FhirSetup;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Patient;

import java.io.IOException;

public class CreatePatient {

    /** Baut Antonie Grünlich */
    public static Patient build() {
        Patient patient = new Patient();

        // Business-ID: Art des Identifiers (MR = Medical record number) + Namensraum + Wert
        patient.addIdentifier()
                .setType(FhirSetup.concept("http://terminology.hl7.org/CodeSystem/v2-0203",
                        "MR", "Medical record number"))
                .setSystem("http://www.kh-uzl.de/fhir/patients")
                .setValue("1133557799"); // Zufallszahl

        patient.addName().setUse(HumanName.NameUse.OFFICIAL)
                .setFamily("Grünlich").addGiven("Antonie");
        patient.addName().setUse(HumanName.NameUse.MAIDEN)
                .setFamily("Buddenbrooks");

        patient.setGender(Enumerations.AdministrativeGender.FEMALE);
        patient.setBirthDateElement(new DateType("1827-08-06"));

        patient.getMaritalStatus().addCoding()
                .setSystem("http://terminology.hl7.org/CodeSystem/v3-MaritalStatus")
                .setCode("M")
                .setDisplay("Married");

        patient.getText().setStatus(Narrative.NarrativeStatus.GENERATED);
        patient.getText().setDivAsString(
                "<div>Antonie Grünlich, geb. Buddenbrooks, geboren am 06.08.1827, verheiratet.</div>");
        return patient;
    }

    /** Aufgabe 1.1: legt Antonie Grünlich an, lädt sie hoch, speichert patient.json. */
    public static Patient run(IGenericClient client) throws IOException {
        // speichert die Server-Fassung inkl. id und meta (versionId, lastUpdated, source)
        return FhirSetup.createAndSave(client, build(), "erste_schritte/patient.json");
    }
}
