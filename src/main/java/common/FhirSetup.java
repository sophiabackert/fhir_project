package common;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.api.PreferReturnEnum;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.rest.client.interceptor.LoggingInterceptor;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FhirSetup {
    public static final FhirContext CTX = FhirContext.forR4();
    private static final String BASE_URL = "https://blaze.imi.uni-luebeck.de/fhir";
    public static final Path OUTPUT_DIR = Path.of("output");

    public static IGenericClient newClient() {
        IGenericClient client = CTX.newRestfulGenericClient(BASE_URL);
        client.setEncoding(ca.uhn.fhir.rest.api.EncodingEnum.JSON);
        client.registerInterceptor(new LoggingInterceptor(true));
        return client;
    }

    /** Setzt die textuelle Zusammenfassung (text.div) einer Ressource. - nur für FHIR Erste Schritte */
    // Ressource → setText
    // Section → narrative
    public static void setText(DomainResource resource, String text) {
        resource.getText().setStatus(Narrative.NarrativeStatus.GENERATED);
        resource.getText().setDivAsString("<div>" + text + "</div>");
    }

    /** CodeableConcept mit genau einem Coding (system, code, display). */
    public static CodeableConcept concept(String system, String code, String display) {
        return new CodeableConcept(new Coding(system, code, display));
    }

    /** Referenz der Form "Typ/id" (ohne Server-Basis und Version) mit Anzeigetext. - nur für FHIR Erste Schritte */
    public static Reference ref(Resource target, String display) {
        return new Reference(target.fhirType() + "/" + target.getIdElement().getIdPart())
                .setDisplay(display);
    }

    /**
     * Legt die Ressource an (POST) und speichert die vom Server zurückgegebene Fassung als JSON-Datei.
     * Erst diese Fassung enthält die vom Server vergebenen Metadaten:
     * id sowie meta.versionId, meta.lastUpdated und meta.source.
     */
    public static <T extends Resource> T createAndSave(IGenericClient client, T resource, String filename) throws IOException {
        MethodOutcome outcome = client.create()
                .resource(resource)
                .prefer(PreferReturnEnum.REPRESENTATION) // Server soll die gespeicherte Ressource zurückschicken
                .execute();
        return storeResult(client, resource, outcome, filename, "Angelegt");
    }

    /**
     * Aktualisiert eine vorhandene Ressource (PUT auf Typ/id, die id muss gesetzt sein).
     * Der Server legt dabei eine neue Version an (meta.versionId wird hochgezählt).
     */
    public static <T extends Resource> T updateAndSave(IGenericClient client, T resource, String filename) throws IOException {
        MethodOutcome outcome = client.update()
                .resource(resource)
                .prefer(PreferReturnEnum.REPRESENTATION)
                .execute();
        return storeResult(client, resource, outcome, filename, "Aktualisiert");
    }

    @SuppressWarnings("unchecked")
    private static <T extends Resource> T storeResult(IGenericClient client, T resource, MethodOutcome outcome,
                                                      String filename, String verb) throws IOException {
        T stored = (T) outcome.getResource();
        if (stored == null) {
            // Fallback, falls der Server keinen Body liefert: Ressource frisch vom Server lesen
            stored = (T) client.read()
                    .resource(resource.getClass())
                    .withId(outcome.getId().getIdPart())
                    .execute();
        }
        System.out.println(verb + ": " + stored.fhirType() + "/" + stored.getIdElement().getIdPart()
                + " (Version " + stored.getMeta().getVersionId() + ") -> " + filename);
        save(stored, filename);
        return stored;
    }

    /** Liest eine bereits vorhandene Ressource (inkl. Metadaten) vom Server und speichert sie als JSON-Datei. */
    public static <T extends Resource> T readAndSave(IGenericClient client, Class<T> type, String id, String filename) throws IOException {
        T stored = client.read().resource(type).withId(id).execute();
        save(stored, filename);
        System.out.println("Gespeichert: " + filename + " <- " + type.getSimpleName() + "/" + id
                + " (Version " + stored.getMeta().getVersionId() + ")");
        return stored;
    }

    /** Liest die id (ohne Typ/Version) aus einer zuvor gespeicherten JSON-Datei. */
    public static String idFromFile(String filename) throws IOException {
        Resource r = (Resource) CTX.newJsonParser()
                .parseResource(Files.readString(OUTPUT_DIR.resolve(filename), StandardCharsets.UTF_8));
        return r.getIdElement().getIdPart();
    }

    /** Schreibt die Ressource als formatiertes JSON (fhir+json) in eine Datei. */
    public static void save(Resource resource, String filename) throws IOException {
        String json = CTX.newJsonParser().setPrettyPrint(true).encodeResourceToString(resource);
        Path path = OUTPUT_DIR.resolve(filename);
        Files.createDirectories(path.getParent());
        Files.writeString(path, json, StandardCharsets.UTF_8);
    }

    /** Narrative für Stellen, die keine DomainResource sind (z.B. Composition.section.text). */
    public static Narrative narrative(String text) {
        Narrative n = new Narrative();
        n.setStatus(Narrative.NarrativeStatus.GENERATED);
        n.setDivAsString("<div>" + text + "</div>");
        return n;
    }
}
