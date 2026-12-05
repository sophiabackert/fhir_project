package ersteschritte;

import common.FhirSetup;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.PractitionerRole;

import java.io.IOException;

public class CreateEncounter {

    private static final String PARTICIPATION_TYPE = "http://terminology.hl7.org/CodeSystem/v3-ParticipationType";

    /** Geplanter stationärer Aufenthalt. Alle übergebenen Ressourcen brauchen eine id. */
    public static Encounter build(Patient patient, Organization station,
                                  PractitionerRole doctorRole, PractitionerRole nurseRole) {
        Encounter enc = new Encounter();

        // Business-ID: Fallnummer (VN = Visit number)
        enc.addIdentifier()
                .setType(FhirSetup.concept("http://terminology.hl7.org/CodeSystem/v2-0203", "VN", "Visit number"))
                .setSystem("http://www.kh-uzl.de/fhir/encounters")
                .setValue("2244668800");

        enc.setStatus(Encounter.EncounterStatus.PLANNED);
        enc.setClass_(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "IMP", "inpatient encounter"));
        enc.setSubject(FhirSetup.ref(patient, patient.getNameFirstRep().getNameAsSingleString()));

        // Beteiligtes Personal: Verweis auf die Rollen auf der Geburtsstation, Typ "attender"
        enc.addParticipant()
                .addType(FhirSetup.concept(PARTICIPATION_TYPE, "ATND", "attender"))
                .setIndividual(FhirSetup.ref(doctorRole, doctorRole.getPractitioner().getDisplay() + " (Arzt)"));
        enc.addParticipant()
                .addType(FhirSetup.concept(PARTICIPATION_TYPE, "ATND", "attender"))
                .setIndividual(FhirSetup.ref(nurseRole, nurseRole.getPractitioner().getDisplay() + " (Krankenschwester)"));

        enc.getPeriod().setStartElement(new DateTimeType("1846-10-01"));

        // Grund des Falls: SNOMED CT kodiert + Freitext
        enc.addReasonCode()
                .addCoding(new Coding("http://snomed.info/sct", "3950001", "Birth (finding)"))
                .setText("Geburt der Tochter Erika");

        enc.setServiceProvider(FhirSetup.ref(station, station.getName()));

        FhirSetup.setText(enc, "Geplanter stationärer Aufenthalt von Antonie Grünlich auf der Geburtsstation "
                + "(MIO Krankenhaus Lübeck) ab 01.10.1846 zur Geburt der Tochter Erika. Beteiligt: "
                + doctorRole.getPractitioner().getDisplay() + " (Arzt), "
                + nurseRole.getPractitioner().getDisplay() + " (Krankenschwester).");
        return enc;
    }

    /** Aufgabe 1.5: Geplanter stationärer Aufenthalt für die Geburt. */
    public static Encounter run(IGenericClient client, Patient patient, Organization station,
                                PractitionerRole doctorRole, PractitionerRole nurseRole) throws IOException {
        return FhirSetup.createAndSave(client, build(patient, station, doctorRole, nurseRole), "erste_schritte/aufenthalt.json");
    }
}
