package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.*;
import java.util.ArrayList;
import java.util.List;

/** FHIR-Miniprojekt: baut das IPS-Dokument für Erika Mustermann (vorerst nur lokal, kein Upload). */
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
        composition.setStatus(Composition.CompositionStatus.PRELIMINARY);
        composition.setType(FhirSetup.concept("http://loinc.org", "60591-5", "Patient summary Document"));
        composition.setDateElement(new DateTimeType(doc.getBundle().getTimestamp()));
        composition.setTitle("Patient Summary – Erika Mustermann"); // Datum in den Titel?
        IpsProblems.addSection(doc, composition, patientRef); //Section Problems
        IpsResults.addSection(doc, composition, patientRef); //Section Laborergebnisse

        List<Reference> allergyRefs = new ArrayList<>();
        allergyRefs.add(doc.add(IpsAllergies.gluten(patientRef), "AllergyIntolerance-uv-ips", "Gluten"));
        allergyRefs.add(doc.add(IpsAllergies.pistazien(patientRef), "AllergyIntolerance-uv-ips", "Pistazien"));
        allergyRefs.add(doc.add(IpsAllergies.penicillin(patientRef), "AllergyIntolerance-uv-ips", "Penicillin"));

        addSection(composition, "Allergies and Intolerances", "48765-2",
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

        addSection(composition, "Medication Summary", "10160-0",
                "History of Medication use Narrative",
                "<ul><li>ASS 100 mg Tablette, 1-0-0</li>"
                        + "<li>Ramipril 5 mg Tablette, 1-0-0</li>"
                        + "<li>Metformin 500 mg Tablette, 1-0-1 zu den Mahlzeiten</li></ul>"
                        + "<p>Stand: Medikationsplan des Hausarztes, 2026-10-01</p>",
                medRefs);

        List<Reference> immunizationRefs = new ArrayList<>();
        immunizationRefs.add(doc.add(IpsImmunization.influenza(patientRef), "Immunization-uv-ips", "Influenza-Impfung"));
        immunizationRefs.add(doc.add(IpsImmunization.pneumokokken(patientRef), "Immunization-uv-ips", "Pneumokokken-Impfung"));

        addSection(composition, "Immunizations", "11369-6",
                "History of Immunization note",
                "<ul><li>2026-10-14: Influenza-Hochdosis-Impfstoff Saison 2026/2027, Charge FLU2026-0815</li>"
                        + "<li>2024-05-22: Pneumokokken-Konjugatimpfstoff PCV20, Charge PNE2024-4711</li></ul>",
                immunizationRefs);

        FhirSetup.save(doc.getBundle(), "ips_bundle.json");
        System.out.println("Gespeichert: output/ips_bundle.json");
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
