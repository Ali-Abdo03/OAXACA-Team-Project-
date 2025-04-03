package uk.ac.rhul.cs2810.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * The {@code OrderItem} class represents an item in an order in the restaurant's order management
 * system. It contains information about the item: quantity, price, associated menu item, and the
 * order it belongs to. This class is mapped to the {@code order_item} table in the database.
 *
 * @author Restaurant Management System
 * @version 1.1
 */
@Entity
@Table(name = "order_item")
public class OrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private int quantity;

  @Column(nullable = false)
  private double price;

  /**
   * Flag indicating whether the item's availability has been confirmed by kitchen staff.
   */
  @Column(name = "availability_confirmed", nullable = false,
      columnDefinition = "BOOLEAN DEFAULT FALSE")
  private boolean availabilityConfirmed = false;

  /**
   * The menu item associated with this order item. This is a many-to-one relationship with
   * MenuItem. The fetch type is set to EAGER to ensure the menu item is always loaded with the
   * order item.
   */
  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "menu_item_id", nullable = false)
  private MenuItem menuItem;

  /**
   * The order that this order item belongs to. This is a many-to-one relationship with Order. The
   * fetch type is set to LAZY to improve performance when loading order items.
   * JsonBackReference is used to handle the bidirectional relationship during JSON serialization.
   */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  @JsonBackReference
  private Order order;

  /**
   * Default constructor for OrderItem. Required by JPA.
   */
  public OrderItem() {}

  /**
   * Constructs an OrderItem with a specified menu item and quantity. The price is automatically set
   * to the menu item's price.
   *
   * @param menuItem the menu item
   * @param quantity the quantity
   */
  public OrderItem(MenuItem menuItem, int quantity) {
    this.menuItem = menuItem;
    this.quantity = quantity;
    this.price = menuItem.getPrice();
  }

  /**
   * Gets the ID of this order item.
   *
   * @return the ID
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the ID of this order item.
   *
   * @param id the ID to set
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Gets the quantity of this order item.
   *
   * @return the quantity
   */
  public int getQuantity() {
    return quantity;
  }

  /**
   * Sets the quantity of this order item.
   *
   * @param quantity the quantity to set
   */
  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }

  /**
   * Gets the price of this order item.
   *
   * @return the price
   */
  public double getPrice() {
    return price;
  }

  /**
   * Sets the price of this order item.
   *
   * @param price the price to set
   */
  public void setPrice(double price) {
    this.price = price;
  }

  /**
   * Gets the menu item associated with this order item.
   *
   * @return the menu item
   */
  public MenuItem getMenuItem() {
    return menuItem;
  }

  /**
   * Sets the menu item associated with this order item.
   *
   * @param menuItem the menu item to set
   */
  public void setMenuItem(MenuItem menuItem) {
    this.menuItem = menuItem;
  }

  /**
   * Gets the order that this order item belongs to.
   *
   * @return the order
   */
  public Order getOrder() {
    return order;
  }

  /**
   * Sets the order that this order item belongs to.
   *
   * @param order the order to set
   */
  public void setOrder(Order order) {
    this.order = order;
  }

  /**
   * Checks if the item's availability has been confirmed by kitchen staff.
   *
   * @return true if availability is confirmed, false otherwise
   */
  public boolean isAvailabilityConfirmed() {
    return availabilityConfirmed;
  }

  /**
   * Sets whether the item's availability has been confirmed by kitchen staff.
   *
   * @param availabilityConfirmed true if availability is confirmed, false otherwise
   */
  public void setAvailabilityConfirmed(boolean availabilityConfirmed) {
    this.availabilityConfirmed = availabilityConfirmed;
  }
}

