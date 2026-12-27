package com.vendormart.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QrCodeServiceTest {

    @Test
    void generatesValidPngQrCode() {
        QrCodeService service = new QrCodeService();
        byte[] png = service.generateQrPng("http://localhost:8080/verify/VM-PASS-2026-TEST01", 256);

        assertNotNull(png);
        assertTrue(png.length > 500, "QR PNG should contain substantial image data");
        // Verify PNG magic signature: 89 50 4E 47
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 0x50, png[1]);
        assertEquals((byte) 0x4E, png[2]);
        assertEquals((byte) 0x47, png[3]);
    }
}
