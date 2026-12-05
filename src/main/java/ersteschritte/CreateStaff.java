package ersteschritte;

import common.FhirSetup;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Practitioner;
import org.hl7.fhir.r4.model.PractitionerRole;

import java.io.IOException;

public class CreateStaff {

    public record Result(Practitioner doctor, PractitionerRole doctorRole,
                         Practitioner nurse, PractitionerRole nurseRole) {}

    private static final String PRACTITIONER_IDS = "http://www.kh-uzl.de/fhir/practitioners";
    private static final String QUALIFICATION = "http://terminology.hl7.org/CodeSystem/v2-0360";

    /** Ärztin Dr. Tina Jantzen */
    public static Practitioner buildDoctor() {
        return newPractitioner("Dr.", "Tina", "Jantzen", Enumerations.AdministrativeGender.FEMALE,
                "MD_00001", "MD", "Doctor of Medicine");
    }

    /** Krankenschwester Celine Schulz */
    public static Practitioner buildNurse() {
        return newPractitioner(null, "Celine", "Schulz", Enumerations.AdministrativeGender.FEMALE,
                "NU_00001", "RN", "Registered Nurse");
    }

    public static PractitionerRole buildDoctorRole(Practitioner doctor, Organization station) {
        return newRole(doctor, station, "doctor", "Doctor", "Arzt auf der Geburtsstation");
    }

    public static PractitionerRole buildNurseRole(Practitioner nurse, Organization station) {
        return newRole(nurse, station, "nurse", "Nurse", "Krankenschwester auf der Geburtsstation");
    }

    /** Aufgabe 1.4: Arzt und Schwester auf der Geburtsstation anlegen. */
    public static Result run(IGenericClient client, Organization station) throws IOException {
        Practitioner doctor = FhirSetup.createAndSave(client, buildDoctor(), "erste_schritte/arzt.json");
        PractitionerRole doctorRole = FhirSetup.createAndSave(client,
                buildDoctorRole(doctor, station), "erste_schritte/arzt_rolle.json");

        Practitioner nurse = FhirSetup.createAndSave(client, buildNurse(), "erste_schritte/schwester.json");
        PractitionerRole nurseRole = FhirSetup.createAndSave(client,
                buildNurseRole(nurse, station), "erste_schritte/schwester_rolle.json");

        return new Result(doctor, doctorRole, nurse, nurseRole);
    }

    private static Practitioner newPractitioner(String prefix, String given, String family,
                                                Enumerations.AdministrativeGender gender,
                                                String identifier, String qualCode, String qualDisplay) {
        Practitioner p = new Practitioner();
        // Business-ID (Personalnummer) im Namensraum des Krankenhauses
        p.addIdentifier().setSystem(PRACTITIONER_IDS).setValue(identifier);
        p.setActive(true);
        HumanName name = p.addName();
        name.setUse(HumanName.NameUse.OFFICIAL).setFamily(family).addGiven(given);
        if (prefix != null) {
            name.addPrefix(prefix);
        }
        p.setGender(gender);
        // Berufsqualifikation (HL7 v2 Tabelle 0360 "Degree/License/Certificate")
        p.addQualification().setCode(FhirSetup.concept(QUALIFICATION, qualCode, qualDisplay));
        FhirSetup.setText(p, (prefix != null ? prefix + " " : "") + given + " " + family + " (" + qualDisplay + ")");
        return p;
    }

    private static PractitionerRole newRole(Practitioner person, Organization station, String code, String display, String text) {
        PractitionerRole role = new PractitionerRole();
        role.setActive(true);
        role.setPractitioner(FhirSetup.ref(person, person.getNameFirstRep().getNameAsSingleString()));
        role.setOrganization(FhirSetup.ref(station, station.getName()));
        role.addCode(FhirSetup.concept("http://terminology.hl7.org/CodeSystem/practitioner-role", code, display));
        FhirSetup.setText(role, text);
        return role;
    }
}
