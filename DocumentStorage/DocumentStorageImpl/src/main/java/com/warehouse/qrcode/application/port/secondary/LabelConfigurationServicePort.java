package com.warehouse.qrcode.application.port.secondary;

import com.warehouse.qrcode.domain.enumeration.LabelFormat;

public interface LabelConfigurationServicePort {
    LabelFormat currentLabelFormat();
}
