package com.warehouse.deliveryreturn.application.port.secondary;

import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;

public interface ReturnLabelServicePort {

    ReturnLabel label(final ReturnLookupResult lookupResult);
}
