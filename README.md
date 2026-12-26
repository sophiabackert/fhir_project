# fhir_project

FHIR-Miniprojekt im Zuge eines Uni Projekts.

Das Java-Programm erzeugt mit [HAPI FHIR](https://hapifhir.io/) (R4) eine
[International Patient Summary (IPS)](https://hl7.org/fhir/uv/ips/) für die fiktive Patientin
Erika Mustermann als Dokument-Bundle. Enthalten sind Probleme, Laborergebnisse, Allergien,
Medikation, Impfungen, Prozeduren, Medizinprodukte und vergangene Diagnosen.

## Aufbau

| Pfad | Inhalt |
| --- | --- |
| `src/main/java/ips` | IPS-Dokument, Einstiegspunkt `IpsMain` |
| `src/main/java/ersteschritte` | Vorübung: einzelne Ressourcen anlegen und abfragen |
| `src/main/java/common` | FHIR-Client und Hilfsmethoden |
| `output` | Erzeugte JSON-Dateien und Link zum hochgeladenen Bundle |
| `tools` | Beispiel-Bundle; Ablageort für den FHIR-Validator |

## Ausführen

Voraussetzung: Java 21 und Maven. Alternativ `IpsMain` direkt in IntelliJ starten.

```bash
mvn compile exec:java -Dexec.mainClass=ips.IpsMain
```

Das Bundle wird in `output/ips_bundle.json` gespeichert (eine vorhandene Datei wird überschrieben).
Mit `-Dexec.args="--upload"` wird es zusätzlich auf den Blaze-Server der Uni Lübeck geladen.
Das geht nur aus dem Uni-Netz.

## Validieren

[`validator_cli.jar`](https://github.com/hapifhir/org.hl7.fhir.core/releases) herunterladen und in
`tools/` ablegen (liegt nicht im Repo), dann:

```bash
java -Duser.language=en -Duser.country=US -jar tools/validator_cli.jar output/ips_bundle.json -version 4.0.1 -ig hl7.fhir.uv.ips
```

Die Spracheinstellung ist nötig, weil der Validator auf einem deutschsprachigen System sonst die
englischen LOINC-Bezeichnungen als Fehler meldet. Ergebnis: 0 Fehler, 2 Warnungen (UCUM-Annotation
in der eGFR-Einheit `mL/min/{1.73_m2}`).
