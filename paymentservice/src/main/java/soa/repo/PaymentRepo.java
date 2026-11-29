
package soa.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Payment;

public interface PaymentRepo extends JpaRepository<Payment, Long> {

    // Find all payments belonging to a customer
    List<Payment> findByUserId(Long userId);

    // Find a particular payment belonging to a customer
    Optional<Payment> findByPaymentIdAndUserId(
            Long paymentId, Long userId);
}
