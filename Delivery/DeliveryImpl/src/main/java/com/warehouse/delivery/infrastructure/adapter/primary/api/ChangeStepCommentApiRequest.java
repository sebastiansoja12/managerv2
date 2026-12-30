package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.Size;

public record ChangeStepCommentApiRequest(@Size(max = 1000) String comment) {
}
