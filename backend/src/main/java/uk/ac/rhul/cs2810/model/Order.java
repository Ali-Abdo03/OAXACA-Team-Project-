package uk.ac.rhul.cs2810.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * The {@code Order} class represents an order in the restaurant's order management system. It
 * contains order information such as order ID, order date, status, total price, table number, and a
 * list of order items. This class is mapped to the {@code orders} table in the database.
 *
 * @author Restaurant Management System
 * @version 1.1
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String orderDate;

  @Column(nullable = false)
  private boolean paid = false;

  public boolean isPaid() {
    return paid;
  }

  public void setPaid(boolean paid) {
    this.paid = paid;
  }

  /**
   * Enum that represents the status of an order.
   */
  public enum OrderStatus {
    PENDING, CONFIRMED, PREPARING, READY, COMPLETED, CANCELLED
  }

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status;

  @Column(nullable = false)
  private double totalPrice;

  @Column(nullable = true)
  private Integer tableNumber;

  /**
   * Timestamp when the order was confirmed by kitchen staff. This is set when the order status
   * changes to CONFIRMED.
   */
  @Column(name = "confirmed_time", nullable = true)
  private String confirmedTime;

  /**
   * The list of items in this order. This is a bidirectional relationship with OrderItem. The
   * cascade type is set to ALL, which means that all operations (persist, merge, remove, refresh,
   * detach) will be cascaded to the associated OrderItem entities. The orphanRemoval is set to
   * true, which means that OrderItem entities that are no longer referenced by this Order will be
   * removed from the database.
   * JsonManagedReference is used to handle the bidirectional relationship during JSON
   * serialization.
   */
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  @JsonManagedReference
  private List<OrderItem> items = new ArrayList<>();

  /**
   * Default constructor for Order. Initializes order date to the current time, sets status to
   * PENDING, and sets total price to 0.0.
   */
  public Order() {
    this.orderDate = LocalDateTime.now().toString();
    this.status = OrderStatus.PENDING;
    this.totalPrice = 0.0;
  }

  /**
   * Constructs an Order with a specified order date and list of order items. Initializes the order
   * status to PENDING and sets the total price to 0.0.
   *
   * @param orderDate the date of the order
   * @param items the list of order items
   */
  public Order(String orderDate, List<OrderItem> items) {
    this.orderDate = orderDate;
    this.items = items;
    this.status = OrderStatus.PENDING;
    this.totalPrice = 0.0;
  }

  /**
   * Constructs an Order with a specified order date.
   *
   * @param orderDate the date of the order
   */
  public Order(String orderDate) {
    this.orderDate = orderDate;
  }

  /**
   * Adds an OrderItem to this Order and sets the bidirectional relationship.
   *
   * @param item the OrderItem to add to this Order
   */
  public void addOrderItem(OrderItem item) {
    items.add(item);
    item.setOrder(this);
  }

  /**
   * Removes an OrderItem from this Order and clears the bidirectional relationship.
   *
   * @param item the OrderItem to remove from this Order
   */
  public void removeOrderItem(OrderItem item) {
    items.remove(item);
    item.setOrder(null);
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

  public String getOrderDate() {
    return orderDate;
  }

  /**
   * Sets the order date.
   *
   * @param orderDate the orderDate to set
   */

  public void setOrderDate(String orderDate) {
    this.orderDate = orderDate;
  }

  /**
   * Gets the status of the order.
   *
   * @return the status of the order
   */
  public OrderStatus getStatus() {
    return status;
  }

  /**
   * Sets the status of the order.
   *
   * @param status the status to set
   */
  public void setStatus(OrderStatus status) {
    this.status = status;
  }

  /**
   * Gets the total price of the order.
   *
   * @return the total price
   */
  public double getTotalPrice() {
    return totalPrice;
  }

  /**
   * Sets the total price of the order.
   *
   * @param totalPrice the total price to set
   */
  public void setTotalPrice(double totalPrice) {
    this.totalPrice = totalPrice;
  }

  /**
   * Gets the table number for this order.
   *
   * @return the table number
   */
  public Integer getTableNumber() {
    return tableNumber;
  }

  /**
   * Sets the table number for this order.
   *
   * @param tableNumber the table number to set
   */
  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  /**
   * Gets the list of order items.
   *
   * @return the list of order items
   */
  public List<OrderItem> getItems() {
    return items;
  }

  /**
   * Sets the list of order items.
   *
   * @param items the list of order items to set
   */
  public void setItems(List<OrderItem> items) {
    this.items = items;
  }

  /**
   * Gets the time when the order was confirmed by kitchen staff.
   *
   * @return the confirmed time
   */
  public String getConfirmedTime() {
    return confirmedTime;
  }

  /**
   * Sets the time when the order was confirmed by kitchen staff.
   *
   * @param confirmedTime the confirmed time to set
   */
  public void setConfirmedTime(String confirmedTime) {
    this.confirmedTime = confirmedTime;
  }
}

