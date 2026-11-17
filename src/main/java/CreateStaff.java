import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Practitioner;
import org.hl7.fhir.r4.model.PractitionerRole;
import org.hl7.fhir.r4.model.Reference;

import java.io.IOException;

public class CreateStaff {

    public record Result(Practitioner doctor, PractitionerRole doctorRole,
                         Practitioner nurse, PractitionerRole nurseRole) {}

    /** Aufgabe 1.4: Arzt und Schwester auf der Geburtsstation anlegen. */
    public static Result run(IGenericClient client, Organization station) throws IOException {
        Practitioner doctor = newPractitioner("Dr.", "Tina", "Jantzen",
                Enumerations.AdministrativeGender.FEMALE);
        doctor = FhirSetup.createAndSave(client, doctor, "arzt.json");
        PractitionerRole doctorRole = newRole(doctor, station, "doctor", "Doctor",
                "Arzt auf der Geburtsstation");
        doctorRole = FhirSetup.createAndSave(client, doctorRole, "arzt_rolle.json");

        Practitioner nurse = newPractitioner(null, "Celine", "Schulz",
                Enumerations.AdministrativeGender.FEMALE);
        nurse = FhirSetup.createAndSave(client, nurse, "schwester.json");
        PractitionerRole nurseRole = newRole(nurse, station, "nurse", "Nurse",
                "Krankenschwester auf der Geburtsstation");
        nurseRole = FhirSetup.createAndSave(client, nurseRole, "schwester_rolle.json");

        return new Result(doctor, doctorRole, nurse, nurseRole);
    }

    private static Practitioner newPractitioner(String prefix, String given, String family, Enumerations.AdministrativeGender gender) {
        Practitioner p = new Practitioner();
        p.setActive(true);
        HumanName name = p.addName();
        name.setUse(HumanName.NameUse.OFFICIAL).setFamily(family).addGiven(given);
        if (prefix != null) {
            name.addPrefix(prefix);
        }
        p.setGender(gender);
        FhirSetup.setText(p, (prefix != null ? prefix + " " : "") + given + " " + family);
        return p;
    }

    private static PractitionerRole newRole(Practitioner person, Organization station, String code, String display, String text) {
        PractitionerRole role = new PractitionerRole();
        role.setActive(true);
        role.setPractitioner(new Reference(person)
                .setDisplay(person.getNameFirstRep().getNameAsSingleString()));
        role.setOrganization(new Reference(station).setDisplay(station.getName()));
        role.addCode().addCoding()
                .setSystem("http://terminology.hl7.org/CodeSystem/practitioner-role")
                .setCode(code)
                .setDisplay(display);
        FhirSetup.setText(role, text);
        return role;
    }
}