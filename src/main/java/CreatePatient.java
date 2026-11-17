import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Patient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class CreatePatient {

    /** Aufgabe 1.1: legt Antonie Grünlich an, lädt sie hoch, speichert patient.json. */
    public static Patient run(IGenericClient client) throws IOException {
        Patient patient = new Patient();

        patient.addIdentifier()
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

        MethodOutcome outcome = client.create()
                .resource(patient)
                .encodedJson()
                .execute();

        patient.setId(outcome.getId().toUnqualifiedVersionless());
        System.out.println("Patient angelegt, ID: " + patient.getIdElement().getIdPart());

        String json = FhirSetup.CTX.newJsonParser().setPrettyPrint(true)
                .encodeResourceToString(patient);
        Files.writeString(Path.of("patient.json"), json, StandardCharsets.UTF_8);

        return patient;
    }
}