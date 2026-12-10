package com.warehouse.returntoken.domain.model;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Predicate;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.exception.ReturnTokenCodeExhaustedException;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeGenerator;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeHasher;
import com.warehouse.returntoken.domain.vo.IssuedReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public class ReturnTokenFactory {

    private static final int MAX_CODE_ATTEMPTS = 10;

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
                                    final UserId issuedBy,
                                    final Predicate<String> digestTaken) {
        final Instant now = clock.instant();
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            final ReturnTokenCode code = codeGenerator.generate();
            final String digest = codeHasher.hash(code);
            if (!digestTaken.test(digest)) {
                final ReturnToken returnToken = ReturnToken.issue(digest, shipmentId, departmentId,
                        operatorId, issuedBy, now, now.plus(lifetime));
                return new IssuedReturnToken(returnToken, code);
            }
        }
        throw new ReturnTokenCodeExhaustedException("Could not draw a unique return token code");
    }
}
