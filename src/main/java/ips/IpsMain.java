package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** FHIR-Miniprojekt: baut das IPS-Dokument für Erika Mustermann 
 * Ohne Argument wird das Bundle nur lokal gespeichert,
 * mit "--upload" zusätzlich auf den Blaze geladen (nur aus dem Uni-Netz erreichbar). */
public class IpsMain {
    public static void main(String[] args) throws Exception {
        IpsDocument doc = new IpsDocument();

        Composition composition = new Composition();
        doc.add(composition, "Composition-uv-ips", null);   // MUSS zuerst rein

        //Composition mit Patient, Author
        Patient erika = IpsPatient.build();
        Reference patientRef = doc.add(erika, "Patient-uv-ips", "Erika Mustermann");

        List<Reference> authorRefs = new ArrayList<>();
        String[][] gruppe = {
                {"Sophia", "Backert"},
                {"Amanda", "Kayserling"}
                // alle Gruppenmitglieder
        };
        for (String[] person : gruppe) {
            Practitioner author = IpsAuthor.build(person[0], person[1]);
            authorRefs.add(doc.add(author, "Practitioner-uv-ips", person[0] + " " + person[1]));
        }

        // Kopfdaten der Composition (Pflichtfelder laut Composition-uv-ips)
        composition.setSubject(patientRef);
        authorRefs.forEach(composition::addAuthor);
        composition.setStatus(Composition.CompositionStatus.FINAL);
        composition.setType(FhirSetup.concept("http://loinc.org", "60591-5", "Patient summary Document"));
        composition.setDateElement(new DateTimeType(doc.getBundle().getTimestamp()));
        composition.setTitle("Patient Summary – Erika Mustermann"); // Datum in den Titel?
        IpsProblems.addSection(doc, composition, patientRef); //Section Problems
        IpsResults.addSection(doc, composition, patientRef); //Section Laborergebnisse

        List<Reference> allergyRefs = new ArrayList<>();
        allergyRefs.add(doc.add(IpsAllergies.gluten(patientRef), "AllergyIntolerance-uv-ips", "Gluten"));
        allergyRefs.add(doc.add(IpsAllergies.pistazien(patientRef), "AllergyIntolerance-uv-ips", "Pistazien"));
        allergyRefs.add(doc.add(IpsAllergies.penicillin(patientRef), "AllergyIntolerance-uv-ips", "Penicillin"));

        addSection(composition, "Allergien und Intoleranzen", "48765-2",
                "Allergies and adverse reactions Document",
                "<ul><li>Gluten (keine weiteren Informationen)</li>"
                        + "<li>Pistazien (keine weiteren Informationen)</li>"
                        + "<li>Penicillin (vermutet, unbestätigt): Gesichtsschwellung und juckender Ausschlag "
                        + "unter Ampicillin/Sulbactam i.v., 2024-03; keine Anaphylaxie</li></ul>",
                allergyRefs);

        Reference assMed       = doc.add(IpsMedication.ass(),       "Medication-uv-ips", "ASS 100 mg");
        Reference ramiprilMed  = doc.add(IpsMedication.ramipril(),  "Medication-uv-ips", "Ramipril 5 mg");
        Reference metforminMed = doc.add(IpsMedication.metformin(), "Medication-uv-ips", "Metformin 500 mg");

        List<Reference> medRefs = new ArrayList<>();
        medRefs.add(doc.add(IpsMedication.assStatement(assMed, patientRef),
                "MedicationStatement-uv-ips", "ASS 100 mg"));
        medRefs.add(doc.add(IpsMedication.ramiprilStatement(ramiprilMed, patientRef),
                "MedicationStatement-uv-ips", "Ramipril 5 mg"));
        medRefs.add(doc.add(IpsMedication.metforminStatement(metforminMed, patientRef),
                "MedicationStatement-uv-ips", "Metformin 500 mg"));

        addSection(composition, "Aktuelle Medikation", "10160-0",
                "History of Medication use Narrative",
                "<ul><li>ASS 100 mg Tablette, 1-0-0</li>"
                        + "<li>Ramipril 5 mg Tablette, 1-0-0</li>"
                        + "<li>Metformin 500 mg Tablette, 1-0-1 zu den Mahlzeiten</li></ul>"
                        + "<p>Stand: Medikationsplan des Hausarztes, 2026-10-01</p>",
                medRefs);

        List<Reference> immunizationRefs = new ArrayList<>();
        immunizationRefs.add(doc.add(IpsImmunization.influenza(patientRef), "Immunization-uv-ips", "Influenza-Impfung"));
        immunizationRefs.add(doc.add(IpsImmunization.pneumokokken(patientRef), "Immunization-uv-ips", "Pneumokokken-Impfung"));

        addSection(composition, "Impfungen", "11369-6",
                "History of Immunization note",
                "<ul><li>2026-10-14: Influenza-Hochdosis-Impfstoff Saison 2026/2027, Charge FLU2026-0815</li>"
                        + "<li>2024-05-22: Pneumokokken-Konjugatimpfstoff PCV20, Charge PNE2024-4711</li></ul>",
                immunizationRefs);

        Reference pneumonieRef = doc.add(IpsPastIllness.pneumonie(patientRef), "Condition-uv-ips", "Postoperative Pneumonie");
        Reference ukshRef      = doc.add(IpsProcedures.uksh(), null, "UKSH Campus Lübeck");
        Reference deviceRef    = doc.add(IpsProcedures.huefte(patientRef), "Device-uv-ips", "Künstliches Hüftgelenk");
        Reference deviceUseRef = doc.add(IpsProcedures.hueftUse(deviceRef, patientRef), "DeviceUseStatement-uv-ips", "Künstliches Hüftgelenk links");

        List<Reference> procedureRefs = new ArrayList<>();
        procedureRefs.add(doc.add(IpsProcedures.tep(patientRef, ukshRef, pneumonieRef, deviceRef),
                "Procedure-uv-ips", "Hüftgelenkersatz links"));
        procedureRefs.add(doc.add(IpsProcedures.koronarangiographie(patientRef),
                "Procedure-uv-ips", "Koronarangiographie"));

        addSection(composition, "Durchgeführte Prozeduren", "47519-4",
                "History of Procedures Document",
                "<ul><li>2024-03-01: Hüftgelenkersatz links (TEP), UKSH Campus Lübeck; Komplikation: postoperative Pneumonie</li>"
                        + "<li>2019-06-12: Koronarangiographie; Verengungen in allen drei Herzkranzgefäßen</li></ul>",
                procedureRefs);

        List<Reference> deviceRefs = new ArrayList<>();
        deviceRefs.add(deviceUseRef);
        addSection(composition, "Medizinprodukte", "46264-8",
                "History of medical device use",
                "<ul><li>Künstliches Hüftgelenk links seit 2024-03-01 (Hersteller/Modell unbekannt)</li></ul>",
                deviceRefs);

        Reference zTepRef = doc.add(IpsPastIllness.zustandNachTep(patientRef),
                "Condition-uv-ips", "Z. n. TEP linkes Hüftgelenk");

        List<Reference> pastRefs = new ArrayList<>();
        pastRefs.add(zTepRef);
        pastRefs.add(pneumonieRef);   // schon bei 1.3.8 im Bundle, hier nur wiederverwendet

        addSection(composition, "Vergangene Diagnosen", "11348-0",
                "History of Past illness note",
                "<ul><li>Z. n. TEP linkes Hüftgelenk (2024-03-01) nach Sturz mit Schenkelhalsfraktur</li>"
                        + "<li>Z. n. postoperativer Pneumonie nach TEP</li></ul>",
                pastRefs);

        // Narrative der Composition (dom-6): kurze Zusammenfassung des Dokuments
        FhirSetup.setText(composition, "Patient Summary für Erika Mustermann (geb. 01.01.1950), "
                + "erstellt von " + String.join(", ", authorRefs.stream().map(Reference::getDisplay).toList())
                + ". Enthält: aktuelle Probleme, Laborergebnisse, Allergien und Intoleranzen, aktuelle Medikation, "
                + "Impfungen, durchgeführte Prozeduren und vergangene Diagnosen.");

        if (Arrays.asList(args).contains("--upload")) {
            // POST auf den Blaze (Content-Type/Accept application/fhir+json über FhirSetup.newClient),
            // gespeichert wird die vom Server zurückgegebene Fassung inkl. id
            Bundle stored = FhirSetup.createAndSave(FhirSetup.newClient(), doc.getBundle(), "ips_bundle.json");
            String link = "https://blaze.imi.uni-luebeck.de/fhir/Bundle/" + stored.getIdElement().getIdPart();
            Files.writeString(FhirSetup.OUTPUT_DIR.resolve("ips_bundle_link.txt"), link + System.lineSeparator(),
                    StandardCharsets.UTF_8);
            System.out.println("Link zum Bundle: " + link + " -> output/ips_bundle_link.txt");
        } else {
            FhirSetup.save(doc.getBundle(), "ips_bundle.json");
            System.out.println("Gespeichert: output/ips_bundle.json (lokal, ohne Upload)");
        }
    }

    static void addSection(Composition c, String title, String loinc, String loincDisplay,
                           String html, List<Reference> entries) {
        Composition.SectionComponent s = c.addSection();
        s.setTitle(title);
        s.setCode(FhirSetup.concept("http://loinc.org", loinc, loincDisplay));
        s.setText(FhirSetup.narrative(html));
        entries.forEach(s::addEntry);
    }

}
