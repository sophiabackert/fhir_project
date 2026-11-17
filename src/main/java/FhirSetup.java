import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.rest.client.interceptor.LoggingInterceptor;
import ca.uhn.fhir.rest.api.MethodOutcome;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FhirSetup {
    public static final FhirContext CTX = FhirContext.forR4();
    private static final String BASE_URL = "https://blaze.imi.uni-luebeck.de/fhir";

    public static IGenericClient newClient() {
        IGenericClient client = CTX.newRestfulGenericClient(BASE_URL);
        client.setEncoding(ca.uhn.fhir.rest.api.EncodingEnum.JSON);
        client.registerInterceptor(new LoggingInterceptor(true));
        return client;
    }

    /** Setzt die textuelle Zusammenfassung (text.div) einer Ressource. */
    public static void setText(DomainResource resource, String text) {
        resource.getText().setStatus(Narrative.NarrativeStatus.GENERATED);
        resource.getText().setDivAsString("<div>" + text + "</div>");
    }

    /** Legt die Ressource an, schreibt die Server-ID zurück und speichert sie als JSON-Datei. */
    public static <T extends Resource> T createAndSave(IGenericClient client, T resource, String filename) throws IOException {
        MethodOutcome outcome = client.create().resource(resource).execute();
        resource.setId(outcome.getId().toUnqualifiedVersionless());
        System.out.println("Angelegt: " + resource.getIdElement().getValue());

        String json = CTX.newJsonParser().setPrettyPrint(true).encodeResourceToString(resource);
        Files.writeString(Path.of(filename), json, StandardCharsets.UTF_8);
        return resource;
    }
}