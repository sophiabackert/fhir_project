package ersteschritte;

import common.FhirSetup;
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
        patient.setId(FhirSetup.idFromFile("erste_schritte/patient.json"));
        patient = FhirSetup.updateAndSave(client, patient, "erste_schritte/patient.json");

        Organization hospital = CreateOrganizations.buildHospital();
        hospital.setId(FhirSetup.idFromFile("erste_schritte/krankenhaus.json"));
        hospital = FhirSetup.updateAndSave(client, hospital, "erste_schritte/krankenhaus.json");

        Organization station = CreateOrganizations.buildStation(hospital);
        station.setId(FhirSetup.idFromFile("erste_schritte/station.json"));
        station = FhirSetup.updateAndSave(client, station, "erste_schritte/station.json");

        Practitioner doctor = CreateStaff.buildDoctor();
        doctor.setId(FhirSetup.idFromFile("erste_schritte/arzt.json"));
        doctor = FhirSetup.updateAndSave(client, doctor, "erste_schritte/arzt.json");

        PractitionerRole doctorRole = CreateStaff.buildDoctorRole(doctor, station);
        doctorRole.setId(FhirSetup.idFromFile("erste_schritte/arzt_rolle.json"));
        doctorRole = FhirSetup.updateAndSave(client, doctorRole, "erste_schritte/arzt_rolle.json");

        Practitioner nurse = CreateStaff.buildNurse();
        nurse.setId(FhirSetup.idFromFile("erste_schritte/schwester.json"));
        nurse = FhirSetup.updateAndSave(client, nurse, "erste_schritte/schwester.json");

        PractitionerRole nurseRole = CreateStaff.buildNurseRole(nurse, station);
        nurseRole.setId(FhirSetup.idFromFile("erste_schritte/schwester_rolle.json"));
        nurseRole = FhirSetup.updateAndSave(client, nurseRole, "erste_schritte/schwester_rolle.json");

        Encounter encounter = CreateEncounter.build(patient, station, doctorRole, nurseRole);
        encounter.setId(FhirSetup.idFromFile("erste_schritte/aufenthalt.json"));
        FhirSetup.updateAndSave(client, encounter, "erste_schritte/aufenthalt.json");
    }
}
