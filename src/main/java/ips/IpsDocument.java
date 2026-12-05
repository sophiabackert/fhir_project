package ips;

import common.FhirSetup;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Resource;

import java.util.Date;
import java.util.UUID;

/**
 * Baut das IPS-Dokument-Bundle (type = document).
 * Die Ressourcen werden nicht einzeln auf den Server geladen, sondern stehen im Bundle
 * und verweisen über urn:uuid-Referenzen aufeinander.
 */
public class IpsDocument {
    public static final String IPS = "http://hl7.org/fhir/uv/ips/StructureDefinition/";
    private final Bundle bundle = new Bundle();

    public IpsDocument() {
        bundle.getMeta().addProfile(IPS + "Bundle-uv-ips");
        bundle.setType(Bundle.BundleType.DOCUMENT);
        // Dokument-Bundles brauchen identifier + timestamp
        bundle.getIdentifier()
                .setSystem("urn:ietf:rfc:3986")
                .setValue("urn:uuid:" + UUID.randomUUID());
        bundle.setTimestamp(new Date());
    }

    /**
     * Hängt die Ressource ans Bundle an, setzt das IPS-Profil und gibt eine Referenz darauf zurück.
     * profile: Name des IPS-Profils (z.B. "Patient-uv-ips") oder null, wenn es keins gibt.
     * Achtung: Die Composition muss als ERSTE Ressource hinzugefügt werden.
     */
    public Reference add(Resource r, String profile, String display) {
        String uuid = UUID.randomUUID().toString();
        r.setId(uuid);
        if (profile != null) {
            r.getMeta().addProfile(IPS + profile);
        }
        bundle.addEntry().setFullUrl("urn:uuid:" + uuid).setResource(r);
        return new Reference("urn:uuid:" + uuid).setDisplay(display);
    }

    public Bundle getBundle() {
        return bundle;
    }
}
