import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Reference;

import java.io.IOException;

public class CreateOrganizations {

    public record Result(Organization hospital, Organization station) {}

    /** Aufgabe 1.3: Krankenhaus und Geburtsstation anlegen. */
    public static Result run(IGenericClient client) throws IOException {

        // 1. Krankenhaus zuerst, damit wir Server-ID bekommen
        Organization hospital = new Organization();
        hospital.setActive(true);
        hospital.setName("MIO Krankenhaus Lübeck");
        hospital.addType().addCoding()
                .setSystem("http://terminology.hl7.org/CodeSystem/organization-type")
                .setCode("prov")
                .setDisplay("Healthcare Provider");
        hospital.addAddress().setCity("Lübeck").setCountry("DE");
        FhirSetup.setText(hospital, "MIO Krankenhaus Lübeck, Lübeck.");
        hospital = FhirSetup.createAndSave(client, hospital, "krankenhaus.json");

        // 2. Geburtsstation, die auf Krankenhaus verweist
        Organization station = new Organization();
        station.setActive(true);
        station.setName("Geburtsstation");
        station.addType().addCoding()
                .setSystem("http://terminology.hl7.org/CodeSystem/organization-type")
                .setCode("dept")
                .setDisplay("Hospital Department");
        station.setPartOf(new Reference(hospital).setDisplay(hospital.getName()));
        FhirSetup.setText(station, "Geburtsstation des MIO Krankenhauses Lübeck.");
        station = FhirSetup.createAndSave(client, station, "station.json");

        return new Result(hospital, station);
    }
}