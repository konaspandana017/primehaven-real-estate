
package soa.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import soa.model.AuthenticatedUser;
import soa.model.Payment;
import soa.service.PaymentService;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // CUSTOMER / ADMIN: Create payment
    @PostMapping
    public ResponseEntity<?> createPayment(
            @RequestBody Payment payment,
            Authentication authentication) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        Payment savedPayment =
                paymentService.createPayment(payment, user.userId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedPayment);
    }

    // ADMIN: View all payments
    @GetMapping
    public ResponseEntity<?> getAllPayments() {

        List<Payment> payments = paymentService.getAllPayments();

        return ResponseEntity.ok(payments);
    }

    // CUSTOMER: View own payment
    // ADMIN: View any payment
    @GetMapping("/{id}")
    public ResponseEntity<?> getPaymentById(
            @PathVariable Long id,
            Authentication authentication) {

        try {
            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            Payment payment;

            if (isAdmin) {
                payment = paymentService.getPaymentById(id);
            } else {
                AuthenticatedUser user =
                        (AuthenticatedUser) authentication.getPrincipal();

                payment = paymentService.getCustomerPayment(
                        id, user.userId());
            }

            return ResponseEntity.ok(payment);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Payment not found.");
        }
    }

    // ADMIN: Change payment status only
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updatePaymentStatus(
            @PathVariable Long id,
            @RequestBody PaymentStatusRequest request) {

        try {
            Payment updatedPayment =
                    paymentService.updatePaymentStatus(
                            id, request.paymentStatus());

            return ResponseEntity.ok(updatedPayment);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    public record PaymentStatusRequest(String paymentStatus) {
    }
}
