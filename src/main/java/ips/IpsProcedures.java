package ips;
import org.hl7.fhir.r4.model.*;
import common.FhirSetup;

public class IpsProcedures {
    private static final String SCT = "http://snomed.info/sct";

    public static Location uksh() {
        Location l = new Location();
        l.setName("UKSH Campus Lübeck");
        FhirSetup.setText(l, "UKSH Campus Lübeck");
        return l;
    }

    public static Device huefte(Reference patientRef) {
        Device d = new Device();
        d.setPatient(patientRef);
        d.setType(FhirSetup.concept(SCT, "303533002", "Hip joint implant (physical object)"));
        d.getType().setText("Künstliches Hüftgelenk (Hersteller/Modell unbekannt)");
        d.addNote().setText("Hersteller und Modell nicht bekannt.");
        FhirSetup.setText(d, "Künstliches Hüftgelenk links, Hersteller und Modell unbekannt");
        return d;
    }

    public static DeviceUseStatement hueftUse(Reference deviceRef, Reference patientRef) {
        DeviceUseStatement u = new DeviceUseStatement();
        u.setStatus(DeviceUseStatement.DeviceUseStatementStatus.ACTIVE);
        u.setSubject(patientRef);
        u.setDevice(deviceRef);
        u.setTiming(new DateTimeType("2024-03-01"));
        CodeableConcept site = FhirSetup.concept(SCT, "303533002", "Hip joint implant (physical object)");
        site.setText("Hüftgelenk links");
        u.setBodySite(site);
        FhirSetup.setText(u, "Künstliches Hüftgelenk links seit 2024-03-01");
        return u;
    }

    public static Procedure tep(Reference patientRef, Reference locationRef,
                                Reference pneumonieRef, Reference deviceRef) {
        Procedure p = new Procedure();
        p.setStatus(Procedure.ProcedureStatus.COMPLETED);
        CodeableConcept code = FhirSetup.concept(SCT, "398010007", "Prosthetic arthroplasty of hip (procedure)");
        code.setText("Hüftgelenkersatz links (TEP)");
        p.setCode(code);
        p.setSubject(patientRef);
        p.setPerformed(new DateTimeType("2024-03-01"));

        p.addBodySite(FhirSetup.concept(SCT, "24136001", "Hip joint structure (body structure)"));   // Hüftgelenk
        p.addBodySite(FhirSetup.concept(SCT, "7771000", "Left (qualifier value)"));   // links

        p.setLocation(locationRef);
        p.addReasonCode(FhirSetup.concept(SCT, "5913000", "Fracture of neck of femur (disorder)")); // Schenkelhalsfraktur
        p.addComplicationDetail(pneumonieRef);
        p.addFocalDevice().setManipulated(deviceRef);
        p.addNote().setText("Komplikation: Lungenentzündung (Pneumonie) nach der Operation.");
        FhirSetup.setText(p, "Hüftgelenkersatz links (TEP) am 01.03.2024, UKSH Campus Lübeck; Komplikation: postoperative Pneumonie");
        return p;
    }

    public static Procedure koronarangiographie(Reference patientRef) {
        Procedure p = new Procedure();
        p.setStatus(Procedure.ProcedureStatus.COMPLETED);
        CodeableConcept code = FhirSetup.concept(SCT, "33367005", "Angiography of coronary artery (procedure)");
        code.setText("Koronarangiographie");
        p.setCode(code);
        p.setSubject(patientRef);
        p.setPerformed(new DateTimeType("2019-06-12"));
        p.setOutcome(new CodeableConcept().setText(
                "Verengungen in allen drei Herzkranzgefäßen (3-Gefäß-KHK); keine Stents oder Bypass-OP, medikamentöse Behandlung"));
        p.addNote().setText("Untersuchung der Herzkranzgefäße mit Kontrastmittel.");
        FhirSetup.setText(p, "Koronarangiographie am 12.06.2019: Verengungen in allen drei Herzkranzgefäßen");
        return p;
    }
}
