package ersteschritte;

import common.FhirSetup;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Patient;

public class Main {
    public static void main(String[] args) throws Exception {
        IGenericClient client = FhirSetup.newClient();

        // Patient patient = CreatePatient.run(client); // 1.1 fertig - nicht nochmal!
        // ListPatientNames.run(client); // 1.2 fertig
        //CreateOrganizations.Result orgs = CreateOrganizations.run(client); // 1.3 fertig

        //für 1.4 - da orgs auskommentiert ist - vorhandene station soll abgerufen werden
//        Organization station = client.read()
//                .resource(Organization.class)
//                .withId("DIPJFFHBWND3AHQL")
//                .execute();

        //CreateStaff.Result staff = CreateStaff.run(client, station); // 1.4 fertig

        // für 1.5
//        Patient patient = client.read().resource(Patient.class).withId("DIPJBP6UHLPZCNAK").execute(); // Antonie Grünlich abrufen
//        Organization station = client.read().resource(Organization.class).withId("DIPJFFHBWND3AHQL").execute(); // Geburtsstation abrufen

        //CreateEncounter.run(client, patient, station, staff.doctorRole(), staff.nurseRole()); // 1.5

        // Überarbeitung nach der Musterlösung: vorhandene Ressourcen per PUT aktualisieren (neue Version,
        // keine Duplikate) und die Server-Fassung inkl. meta in die JSON-Dateien schreiben
        //UpdateExistingResources.run(client);

        // Nur JSON-Dateien neu vom Server holen, ohne etwas zu ändern:
        // RefreshJsonFiles.run(client);
    }
}
