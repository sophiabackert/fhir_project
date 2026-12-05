package ersteschritte;

import common.FhirSetup;
import ca.uhn.fhir.rest.api.SummaryEnum;
import ca.uhn.fhir.rest.api.SearchTotalModeEnum;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.util.BundleUtil;
import org.hl7.fhir.instance.model.api.IBaseBundle;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Patient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ListPatientNames {

    /** Aufgabe 1.2: schreibt "Vorname Nachname" aller Patienten in namensliste.txt. */
    public static void run(IGenericClient client) throws IOException {
        // 1) Gegenprobe: Wie viele Patienten gibt es laut Server?
        Bundle countBundle = client.search()
                .forResource(Patient.class)
                .summaryMode(SummaryEnum.COUNT)
                .totalMode(SearchTotalModeEnum.ACCURATE)
                .returnBundle(Bundle.class)
                .execute();
        System.out.println("Patienten laut Server: " + countBundle.getTotal());

        // 2) Alle Patienten holen, aber nur mit dem Element "name"
        Bundle bundle = client.search()
                .forResource(Patient.class)
                .elementsSubset("name")
                .count(100)
                .returnBundle(Bundle.class)
                .execute();

        List<String> names = new ArrayList<>();
        int skipped = 0;
        int pages = 0;
        while (bundle != null) {
            pages++;
            for (Patient p : BundleUtil.toListOfResourcesOfType(FhirSetup.CTX, bundle, Patient.class)) {
                String name = displayName(p);
                if (name == null) {
                    skipped++;
                    System.out.println("Ohne Namen übersprungen: Patient/" + p.getIdElement().getIdPart());
                } else {
                    names.add(name);
                }
            }
            bundle = (bundle.getLink(IBaseBundle.LINK_NEXT) != null)
                    ? client.loadPage().next(bundle).execute()
                    : null;
        }

        Files.createDirectories(FhirSetup.OUTPUT_DIR.resolve("erste_schritte"));
        Files.write(FhirSetup.OUTPUT_DIR.resolve("erste_schritte").resolve("namensliste.txt"), names, StandardCharsets.UTF_8);
        System.out.println(names.size() + " Namen in namensliste.txt geschrieben, "
                + skipped + " ohne Namen übersprungen, " + pages + " Seite(n).");
    }

    /** Vorname(n) + Nachname, bevorzugt aus dem official-Namen. Null, wenn nichts da ist. */
    static String displayName(Patient p) {
        HumanName n = p.getName().stream()
                .filter(x -> x.getUse() == HumanName.NameUse.OFFICIAL)
                .findFirst()
                .orElse(p.hasName() ? p.getName().get(0) : null);
        if (n == null) return null;
        String given = n.getGivenAsSingleString();
        String family = n.getFamily();
        String full = ((given == null ? "" : given) + " " + (family == null ? "" : family)).trim();
        return full.isEmpty() ? null : full;
    }
}