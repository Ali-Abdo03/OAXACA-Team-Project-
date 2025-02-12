package uk.ac.rhul.cs2810.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;


/**
 * The {@code OrderItem} class represents an item in an order including the menu item, quantity
 * ordered and its link to the {@code Order} and {@code MenuItem} entities. It is mapped to the
 * {@code OrderItems} table in the database.
 *
 * @author Albert Gurung
 * @version 1.0
 */

@Entity
public class OrderItem {

  @Id
  @GeneratedValue
  private Long id;

  @ManyToOne
  @JoinColumn(name = "order_id")
  private Order order;

  @ManyToOne
  @JoinColumn(name = "menu_item_id")
  private MenuItem menuItem;

  private Integer quantity;

  /**
   * Default OrderItem constructor for JPA.
   */
  public OrderItem() {

  }

  /**
   * Constructor to create a new {@code OrderItem} with specified values.
   *
   * @param order the Order for this item.
   * @param menuItem the MenuItem for this item.
   * @param quantity the quantity of the item ordered.
   */
  public OrderItem(Order order, MenuItem menuItem, Integer quantity) {
    this.order = order;
    this.menuItem = menuItem;
    this.quantity = quantity;
  }

  /**
   * Get the ID of the order item.
   *
   * @return the ID of the order item.
   */
  public Long getId() {
    return id;
  }

  /**
   * Set the ID of the order item.
   *
   * @param id the ID of the order item.
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Get the Order for this item.
   *
   * @return the Order for this item.
   */
  public Order getOrder() {
    return order;
  }

  /**
   * Set the Order for this item.
   *
   * @param order the Order for this item.
   */
  public void setOrder(Order order) {
    this.order = order;
  }

  /**
   * Get the MenuItem for this order item.
   *
   * @return the MenuItem for this order item.
   */
  public MenuItem getMenuItem() {
    return menuItem;
  }

  /**
   * Set the MenuItem for this order item.
   *
   * @param menuItem the MenuItem for this order item.
   */
  public void setMenuItem(MenuItem menuItem) {
    this.menuItem = menuItem;
  }

  /**
   * Get the quantity of the item ordered.
   *
   * @return the quantity of the item.
   */
  public int getQuantity() {
    return quantity;
  }

  /**
   * Set the quantity of the item ordered.
   *
   * @param quantity the quantity to set of the menu item ordered.
   */
  public void setQuantity(Integer quantity) {
    if (quantity < 0) {
      throw new IllegalArgumentException("Quantity cannot be negative");
    }
    this.quantity = quantity;
  }
}
