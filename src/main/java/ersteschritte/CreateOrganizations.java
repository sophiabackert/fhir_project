package ersteschritte;

import common.FhirSetup;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Organization;

import java.io.IOException;

public class CreateOrganizations {

    public record Result(Organization hospital, Organization station) {}

    private static final String ORG_TYPE = "http://terminology.hl7.org/CodeSystem/organization-type";

    /** Krankenhaus */
    public static Organization buildHospital() {
        Organization hospital = new Organization();
        hospital.addIdentifier()
                .setSystem("http://luebeck.de/fhir/hospitals")
                .setValue("mio-kh-uzl");
        hospital.setActive(true);
        hospital.setName("MIO Krankenhaus Lübeck");
        hospital.addType(FhirSetup.concept(ORG_TYPE, "prov", "Healthcare Provider"));
        hospital.addAddress().setCity("Lübeck").setCountry("DE");
        FhirSetup.setText(hospital, "MIO Krankenhaus Lübeck, Lübeck.");
        return hospital;
    }

    /** Geburtsstation als Fachabteilung des Krankenhauses (hospital muss eine id haben) */
    public static Organization buildStation(Organization hospital) {
        Organization station = new Organization();
        station.addIdentifier()
                .setSystem("http://www.kh-uzl.de/fhir/departments")
                .setValue("FA_OBS");
        station.setActive(true);
        station.setName("Geburtsstation");
        station.addType(FhirSetup.concept(ORG_TYPE, "dept", "Hospital Department"));
        station.setPartOf(FhirSetup.ref(hospital, hospital.getName()));
        FhirSetup.setText(station, "Geburtsstation des MIO Krankenhauses Lübeck.");
        return station;
    }

    /** Aufgabe 1.3: Krankenhaus und Geburtsstation anlegen */
    public static Result run(IGenericClient client) throws IOException {
        // Krankenhaus zuerst, damit die Station per partOf auf dessen Server-ID verweisen kann
        Organization hospital = FhirSetup.createAndSave(client, buildHospital(), "erste_schritte/krankenhaus.json");
        Organization station = FhirSetup.createAndSave(client, buildStation(hospital), "erste_schritte/station.json");
        return new Result(hospital, station);
    }
}
