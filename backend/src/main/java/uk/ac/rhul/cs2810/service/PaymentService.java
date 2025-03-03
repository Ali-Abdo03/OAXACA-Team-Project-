package uk.ac.rhul.cs2810.service;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.param.ChargeCreateParams;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * Service class for handling payment processing using Stripe API.
 */
@Service
public class PaymentService {

  @Autowired
  private OrderRepository orderRepository;

  /**
   * Processes a payment using Stripe and updates the order status upon success.
   *
   * @param token The Stripe token representing the payment source.
   * @param amount The amount to be charged (in GBP).
   * @param orderId The ID of the order associated with this payment.
   * @return The Stripe Charge object containing payment details.
   * @throws StripeException If an error occurs while processing the payment.
   */
  public Charge processPayment(String token, double amount, Long orderId) throws StripeException {
    // Convert amount to cents
    long amountInCent = Math.round(amount * 100);

    // Create charge parameters
    ChargeCreateParams params =
        ChargeCreateParams.builder().setAmount(amountInCent).setCurrency("gbp")
            .setDescription("Oaxaca Restaurant - Order #" + orderId).setSource(token).build();

    // Create the charge
    Charge charge = Charge.create(params);

    // Update order status if payment is successful
    if (charge.getPaid()) {
      Optional<Order> orderOpt = orderRepository.findById(orderId);
      if (orderOpt.isPresent()) {
        Order order = orderOpt.get();
        order.setStatus(Order.OrderStatus.COMPLETED);
        orderRepository.save(order);
      }
    }

    return charge;
  }
}
