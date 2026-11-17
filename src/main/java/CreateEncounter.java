import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Reference;

import java.io.IOException;

public class CreateEncounter {

    /** Aufgabe 1.5: Geplanter stationärer Aufenthalt für die Geburt. */
    public static Encounter run(IGenericClient client, Patient patient, Organization station)
            throws IOException {
        Encounter enc = new Encounter();
        enc.setStatus(Encounter.EncounterStatus.PLANNED);
        enc.setClass_(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "IMP", "inpatient encounter"));
        enc.setSubject(new Reference(patient)
                .setDisplay(patient.getNameFirstRep().getNameAsSingleString()));
        enc.getPeriod().setStartElement(new DateTimeType("1846-10-01"));
        enc.addReasonCode().setText("Geburt der Tochter Erika");
        enc.setServiceProvider(new Reference(station).setDisplay(station.getName()));

        FhirSetup.setText(enc, "Geplanter stationärer Aufenthalt von Antonie Grünlich auf der Geburtsstation "
                        + "(MIO Krankenhaus Lübeck) ab 01.10.1846 zur Geburt der Tochter Erika.");

        return FhirSetup.createAndSave(client, enc, "aufenthalt.json");
    }
}