package com.warehouse.returning.infrastructure.adapter.primary;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.returning.application.port.primary.ClientReturnRequestPort;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ClientReturnCreatedResponse;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestAcceptedResponse;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestCodeRequest;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestConfirmationRequest;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestOperatorResponse;
import com.warehouse.returning.infrastructure.adapter.primary.mapper.ClientReturnRequestApiMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/public/return-requests")
public class ClientReturnRequestController {

    private final ClientReturnRequestPort clientReturnRequestPort;
    private final ClientReturnRequestApiMapper mapper = new ClientReturnRequestApiMapper();

    public ClientReturnRequestController(final ClientReturnRequestPort clientReturnRequestPort) {
        this.clientReturnRequestPort = clientReturnRequestPort;
    }

    @GetMapping("/operators")
    public List<ReturnRequestOperatorResponse> operators() {
        return clientReturnRequestPort.findOperators().stream().map(mapper::map).toList();
    }

    @PostMapping("/codes")
    public ResponseEntity<ReturnRequestAcceptedResponse> requestCode(
            @RequestBody @Valid final ReturnRequestCodeRequest request) {
        clientReturnRequestPort.requestCode(mapper.map(request));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ReturnRequestAcceptedResponse.ACCEPTED);
    }

    @PostMapping("/codes/verifications")
    public ClientReturnCreatedResponse confirm(@RequestBody @Valid final ReturnRequestConfirmationRequest request) {
        return mapper.map(clientReturnRequestPort.confirm(mapper.map(request)));
    }
}
