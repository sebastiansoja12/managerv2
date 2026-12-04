package com.warehouse.returntoken.domain.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ReturnTokenId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.IssuedReturnToken;

public class ReturnTokenFactory {

    private final Clock clock;
    private final Duration lifetime;
    private final ReturnTokenCodeGenerator codeGenerator;
    private final ReturnTokenCodeHasher codeHasher;

    public ReturnTokenFactory(final Clock clock,
                              final Duration lifetime,
                              final ReturnTokenCodeGenerator codeGenerator,
                              final ReturnTokenCodeHasher codeHasher) {
        this.clock = clock;
        this.lifetime = lifetime;
        this.codeGenerator = codeGenerator;
        this.codeHasher = codeHasher;
    }

    public IssuedReturnToken create(final ShipmentId shipmentId,
                                    final DepartmentId departmentId,
                                    final OperatorId operatorId,
                                    final UserId issuedBy) {
        final Instant now = clock.instant();
        final String code = codeGenerator.generate();
        final ReturnToken returnToken = new ReturnToken(ReturnTokenId.nextId(), codeHasher.hash(code), shipmentId,
                departmentId, operatorId, ReturnTokenStatus.ISSUED, 0, now.plus(lifetime), now, now, null, null,
                null, null, issuedBy, null, null, null);
        return new IssuedReturnToken(returnToken, code);
    }
}
