package uk.ac.rhul.cs2810.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.sql.Timestamp;


/**
 * The {@code Order} class represents an order in the restaurant's order management system. It
 * contains order information: order ID; order date. This class is mapped to the {@code Orders}
 * table in the database.
 *
 * @author Albert Gurung
 * @version 1.0
 */
@Entity
public class Order {

  @Id
  @GeneratedValue
  private Long id;

  private Timestamp orderDate;

  /**
   * Default constructor for JPA.
   */
  public Order() {

  }

  /**
   * Creates order with a fixed order date time stamp.
   *
   * @param orderDate the orderDate as a time stamp.
   */
  public Order(Timestamp orderDate) {
    this.orderDate = orderDate;
  }

  /**
   * Returns the order ID.
   *
   * @return the id
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the order ID.
   *
   * @param id the id to set
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Returns the order date.
   *
   * @return the orderDate
   */
  public Timestamp getOrderDate() {
    return orderDate;
  }

  /**
   * Sets the order date.
   *
   * @param orderDate the orderDate to set
   */
  public void setOrderDate(Timestamp orderDate) {
    this.orderDate = orderDate;
  }

}
