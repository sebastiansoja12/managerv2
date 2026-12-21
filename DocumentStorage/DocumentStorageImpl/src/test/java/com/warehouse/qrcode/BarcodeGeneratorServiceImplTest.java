package com.warehouse.qrcode;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lowagie.text.Image;
import com.warehouse.qrcode.application.service.BarcodeGeneratorService;
import com.warehouse.qrcode.application.service.BarcodeGeneratorServiceImpl;

public class BarcodeGeneratorServiceImplTest {

    @Test
    public void shouldCreateQrCodeImage() throws Exception {
        final BarcodeGeneratorService barcodeGeneratorService = new BarcodeGeneratorServiceImpl();
        final String barcodeText = "INP000000123";

        final Image resultImage = barcodeGeneratorService.generateQRCodeImage(barcodeText);

        assertThat(resultImage).isNotNull();
        assertThat(resultImage.getWidth()).isEqualTo(400);
        assertThat(resultImage.getHeight()).isEqualTo(400);
    }
}
