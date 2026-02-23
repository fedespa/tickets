package com.ticket.app.modules.purchase.api.controller;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.modules.purchase.api.request.BuyerRequest;
import com.ticket.app.modules.purchase.api.request.CreateOrderRequest;
import com.ticket.app.modules.purchase.api.response.CreateOrderResponse;
import com.ticket.app.modules.purchase.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping("/orders")
    public ResponseEntity<CreateOrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        BuyerRequest buyer;

        if (userDetails != null) {
            buyer = new BuyerRequest(
                    userDetails.getUsername(),
                    userDetails.getFullName(),
                    userDetails.getDocumentNumber()
            );
        } else {
            if (request.buyer() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requiere información del comprador.");
            }

            buyer = request.buyer();
        }

        CreateOrderResponse response = this.purchaseService.createOrder(request, buyer);

        return ResponseEntity.ok(response);

    }

}
