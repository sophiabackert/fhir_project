import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Holt die bereits angelegten Ressourcen erneut vom Server und überschreibt die JSON-Dateien,
 * damit sie die vom Server vergebenen Metadaten (meta.versionId, meta.lastUpdated, meta.source) enthalten.
 * Typ und ID werden aus der jeweiligen Datei gelesen – es wird nichts neu angelegt.
 */
public class RefreshJsonFiles {

    private static final List<String> FILES = List.of(
            "patient.json", "krankenhaus.json", "station.json",
            "arzt.json", "arzt_rolle.json", "schwester.json", "schwester_rolle.json",
            "aufenthalt.json");

    public static void run(IGenericClient client) throws IOException {
        for (String file : FILES) {
            Path path = FhirSetup.OUTPUT_DIR.resolve(file);
            if (!Files.exists(path)) {
                System.out.println("Übersprungen (Datei fehlt): " + file);
                continue;
            }
            Resource local = (Resource) FhirSetup.CTX.newJsonParser()
                    .parseResource(Files.readString(path, StandardCharsets.UTF_8));
            String id = local.getIdElement().getIdPart();
            if (id == null) {
                System.out.println("Übersprungen (keine ID in Datei): " + file);
                continue;
            }
            FhirSetup.readAndSave(client, local.getClass(), id, file);
        }
    }
}
