package uk.ac.rhul.cs2810.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for Stripe payment integration. Initializes the Stripe API with the key
 * provided in application properties.
 */
@Configuration
public class StripeConfig {

  @Value("${stripe.api.key}")
  private String stripeApiKey;

  /**
   * Initializes Stripe with the API key after bean construction.
   */
  @PostConstruct
  public void init() {
    Stripe.apiKey = stripeApiKey;
  }
}
