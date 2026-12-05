package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Practitioner;

public class IpsAuthor {

    /** Gruppenmitglied als Autor der IPS. */
    public static Practitioner build(String given, String family) {
        Practitioner p = new Practitioner();
        p.addName()
                .setUse(HumanName.NameUse.OFFICIAL)
                .setFamily(family)
                .addGiven(given);
        FhirSetup.setText(p, given + " " + family + " (Autoren der Patient Summary)");
        return p;
    }
}