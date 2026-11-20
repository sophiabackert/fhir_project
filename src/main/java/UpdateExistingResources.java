import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Practitioner;
import org.hl7.fhir.r4.model.PractitionerRole;

import java.io.IOException;

/**
 * Überarbeitet die bereits auf Blaze angelegten Ressourcen (Aufgaben 1.1, 1.3–1.5).
 * Die Ressourcen werden mit denselben build-Methoden wie beim Anlegen erzeugt, bekommen aber
 * die vorhandene id aus der jeweiligen JSON-Datei und werden per PUT aktualisiert.
 * Dadurch entsteht keine Kopie, sondern eine neue Version (meta.versionId) derselben Ressource.
 */
public class UpdateExistingResources {

    public static void run(IGenericClient client) throws IOException {
        Patient patient = CreatePatient.build();
        patient.setId(FhirSetup.idFromFile("patient.json"));
        patient = FhirSetup.updateAndSave(client, patient, "patient.json");

        Organization hospital = CreateOrganizations.buildHospital();
        hospital.setId(FhirSetup.idFromFile("krankenhaus.json"));
        hospital = FhirSetup.updateAndSave(client, hospital, "krankenhaus.json");

        Organization station = CreateOrganizations.buildStation(hospital);
        station.setId(FhirSetup.idFromFile("station.json"));
        station = FhirSetup.updateAndSave(client, station, "station.json");

        Practitioner doctor = CreateStaff.buildDoctor();
        doctor.setId(FhirSetup.idFromFile("arzt.json"));
        doctor = FhirSetup.updateAndSave(client, doctor, "arzt.json");

        PractitionerRole doctorRole = CreateStaff.buildDoctorRole(doctor, station);
        doctorRole.setId(FhirSetup.idFromFile("arzt_rolle.json"));
        doctorRole = FhirSetup.updateAndSave(client, doctorRole, "arzt_rolle.json");

        Practitioner nurse = CreateStaff.buildNurse();
        nurse.setId(FhirSetup.idFromFile("schwester.json"));
        nurse = FhirSetup.updateAndSave(client, nurse, "schwester.json");

        PractitionerRole nurseRole = CreateStaff.buildNurseRole(nurse, station);
        nurseRole.setId(FhirSetup.idFromFile("schwester_rolle.json"));
        nurseRole = FhirSetup.updateAndSave(client, nurseRole, "schwester_rolle.json");

        Encounter encounter = CreateEncounter.build(patient, station, doctorRole, nurseRole);
        encounter.setId(FhirSetup.idFromFile("aufenthalt.json"));
        FhirSetup.updateAndSave(client, encounter, "aufenthalt.json");
    }
}
