
package soa.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import soa.model.Payment;
import soa.repo.PaymentRepo;

@Service
public class PaymentService {

    private final PaymentRepo paymentRepo;

    public PaymentService(PaymentRepo paymentRepo) {
        this.paymentRepo = paymentRepo;
    }

    // CUSTOMER: Create payment
    public Payment createPayment(Payment payment, Long userId) {

        payment.setPaymentId(null);
        payment.setUserId(userId);
        payment.setPaymentStatus("PENDING");
        payment.setPaymentDate(LocalDateTime.now());

        return paymentRepo.save(payment);
    }

    // ADMIN: View all payments
    public List<Payment> getAllPayments() {
        return paymentRepo.findAll();
    }

    // CUSTOMER: View own payments
    public List<Payment> getCustomerPayments(Long userId) {
        return paymentRepo.findByUserId(userId);
    }

    // ADMIN: View any payment
    public Payment getPaymentById(Long id) {
        return paymentRepo.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));
    }

    // CUSTOMER: View a particular payment belonging to them
    public Payment getCustomerPayment(Long paymentId, Long userId) {
        return paymentRepo.findByPaymentIdAndUserId(paymentId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));
    }

    // ADMIN: Change payment status only
    public Payment updatePaymentStatus(Long id, String status) {

        Payment existing = getPaymentById(id);

        if (!List.of("PENDING", "SUCCESS", "FAILED", "REFUNDED")
                .contains(status)) {
            throw new IllegalArgumentException("Invalid payment status");
        }

        existing.setPaymentStatus(status);

        return paymentRepo.save(existing);
    }
}
