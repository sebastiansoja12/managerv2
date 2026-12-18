package com.warehouse.deliverycollect.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;

public interface ProcessHubServicePort {
    void registerCollectRejection(final ProcessId processId, final CollectDetail collectDetail,
                                  final CollectFailureReason failureReason);
}
