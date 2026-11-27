package com.healthcare.util;

import com.healthcare.model.Appointment;
import com.healthcare.model.MedicalRecord;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the PDF consultation summary and the doctor's digital sign-off.
 */
class PdfReportGeneratorTest {

    private Appointment appointment() {
        Appointment a = new Appointment();
        a.setId(101);
        a.setDoctorId(2);
        a.setPatientId(7);
        a.setDoctorName("Anita Mehta");
        a.setDoctorSpecialization("Cardiology");
        a.setPatientName("Rahul Verma");
        a.setAppointmentDate(LocalDate.of(2026, 11, 20));
        a.setStartTime(LocalTime.of(10, 0));
        a.setEndTime(LocalTime.of(10, 30));
        a.setReason("Chest pain");
        return a;
    }

    private MedicalRecord record(String diagnosis) {
        MedicalRecord r = new MedicalRecord();
        r.setId(9);
        r.setAppointmentId(101);
        r.setDiagnosis(diagnosis);
        r.setPrescription("Aspirin 75mg once daily");
        r.setRecordDate(LocalDate.of(2026, 11, 20));
        return r;
    }

    @Test
    @DisplayName("Generates a real PDF that includes the doctor's digital sign-off")
    void generatesSignedPdf() throws Exception {
        Appointment a = appointment();
        MedicalRecord r = record("Stable angina");
        byte[] pdf = PdfReportGenerator.generateAppointmentPdf(a, r, "CareFirst Hospital");

        assertTrue(pdf.length > 1000);
        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));

        String text = new PdfTextExtractor(new PdfReader(pdf)).getTextFromPage(1);
        assertTrue(text.contains("Digitally signed by Dr. Anita Mehta"), text);
        assertTrue(text.contains(PdfReportGenerator.verificationCode(a, r)));
    }

    @Test
    @DisplayName("Summary without a clinical record has no sign-off")
    void unsignedWithoutRecord() throws Exception {
        byte[] pdf = PdfReportGenerator.generateAppointmentPdf(appointment(), null, null);
        String text = new PdfTextExtractor(new PdfReader(pdf)).getTextFromPage(1);
        assertFalse(text.contains("Digitally signed"));
    }

    @Test
    @DisplayName("Verification code has the XXXX-XXXX-XXXX format and changes if the diagnosis is edited")
    void verificationCodeIsTamperEvident() {
        Appointment a = appointment();
        String original = PdfReportGenerator.verificationCode(a, record("Stable angina"));
        String edited = PdfReportGenerator.verificationCode(a, record("No findings"));

        assertTrue(original.matches("[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}"), original);
        assertEquals(original, PdfReportGenerator.verificationCode(a, record("Stable angina")));
        assertNotEquals(original, edited);
    }
}
