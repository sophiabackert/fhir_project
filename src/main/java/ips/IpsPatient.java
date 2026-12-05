package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.*;

import java.util.Date;

public class IpsPatient {

    public static Patient build() {
        Patient p = new Patient();
        // 1) Namen
        p.addName().setUse(HumanName.NameUse.OFFICIAL).setFamily("Mustermann").addGiven("Erika");
        p.addName().setUse(HumanName.NameUse.MAIDEN).setFamily("Beispielfrau");

        // 2) Geschlecht + Geburtsdatum
        p.setGender(Enumerations.AdministrativeGender.FEMALE);
        p.setBirthDateElement(new DateType("1950-01-01"));
        //p.setBirthDate(new Date(1950, 01, 01)); //welche variante ist besser? - gibt falschen Wert - andere Variante ist korrekt

        // 3) Adresse
        p.addAddress()
                .setUse(Address.AddressUse.HOME)
                .addLine("Musterstraße 123")
                .setPostalCode("23562")
                .setCity("Lübeck")
                .setCountry("DEU") // in IPS-Doku steht: ISO 3166 3 letter codes can be used - ist aber nicht Pflicht
                .setText("Musterstraße 123, 23562 Lübeck, Deutschland");

        // 4) Geburtsort (Extension)
        p.addExtension()
                .setUrl("http://hl7.org/fhir/StructureDefinition/patient-birthPlace")
                .setValue(new Address().setCity("Musterstadt"));
                //hier auch Country 'DEU' setzen? steht nicht in der Aufgabe

        // 5) Narrative
        FhirSetup.setText(p, "Erika Mustermann (geb. Beispielfrau), geboren am 01.01.1950 in Musterstadt, weiblich, "
                + "wohnhaft in der Musterstraße 123, 23562 Lübeck, Deutschland");

        return p;
    }
}