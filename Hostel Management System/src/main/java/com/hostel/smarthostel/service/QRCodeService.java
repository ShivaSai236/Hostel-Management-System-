package com.hostel.smarthostel.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.hostel.smarthostel.entity.OutingRequest;
import com.hostel.smarthostel.entity.QRCode;
import com.hostel.smarthostel.repository.QRCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QRCodeService {

    private static final int QR_SIZE = 300;
    // QR pass is valid for 4 hours from generation, independent of the outing's expected return time
    private static final long VALIDITY_HOURS = 4;

    private final QRCodeRepository qrCodeRepository;

    public QRCode generate(OutingRequest outingRequest) {
        String codeValue = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        QRCode qrCode = QRCode.builder()
                .outingRequest(outingRequest)
                .codeValue(codeValue)
                .generatedAt(now)
                .expiresAt(now.plusHours(VALIDITY_HOURS))
                .status(QRCode.QRStatus.ACTIVE)
                .build();

        return qrCodeRepository.save(qrCode);
    }

    /** Renders the QR code as a PNG byte array, ready to be returned from a controller. */
    public byte[] renderPng(String codeValue) throws WriterException, IOException {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(codeValue, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }

    /** Looks up which outing request a given QR token belongs to (used after a successful scan). */
    public Long findOutingIdByCode(String codeValue) {
        return qrCodeRepository.findByCodeValue(codeValue)
                .orElseThrow(() -> new IllegalStateException("Invalid QR code"))
                .getOutingRequest()
                .getId();
    }

    /** Validates and consumes a QR code at the gate. Returns true if the scan is accepted. */
    public boolean validateAndConsume(String codeValue) {
        QRCode qrCode = qrCodeRepository.findByCodeValue(codeValue)
                .orElseThrow(() -> new IllegalStateException("Invalid QR code"));

        if (qrCode.getStatus() != QRCode.QRStatus.ACTIVE) {
            throw new IllegalStateException("QR code already used or expired");
        }

        if (LocalDateTime.now().isAfter(qrCode.getExpiresAt())) {
            qrCode.setStatus(QRCode.QRStatus.EXPIRED);
            qrCodeRepository.save(qrCode);
            throw new IllegalStateException("QR code has expired");
        }

        qrCode.setStatus(QRCode.QRStatus.USED);
        qrCode.setUsedAt(LocalDateTime.now());
        qrCodeRepository.save(qrCode);
        return true;
    }
}
