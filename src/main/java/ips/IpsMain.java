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
        IpsProblems.addSection(doc, composition, patientRef);

        FhirSetup.save(doc.getBundle(), "ips_bundle.json");
        System.out.println("Gespeichert: output/ips_bundle.json");
    }
}
