package uk.ac.rhul.cs2810.model;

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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The {@code Order} class represents an order in the restaurant's order management system. It
 * contains order information: order ID; order date. This class is mapped to the {@code Orders}
 * table in the database.
 *
 * @author Albert Gurung
 * @version 1.0
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String orderDate;
  
  /**
   * Enum that represents the status of an order.
   */
  public enum OrderStatus {
    PENDING, PREPARING, READY, COMPLETED, CANCELLED
  }
  
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status;
  
  @Column(nullable = false)
  private double totalPrice;
  
  @Column(nullable = true)
  private Integer tableNumber;
  
  public Integer getTableNumber() {
    return tableNumber;
  }

  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }
  
  public double getTotalPrice() {
    return totalPrice;
  }

  public void setTotalPrice(double totalPrice) {
    this.totalPrice = totalPrice;
  }
  
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();
  
  public List<OrderItem> getItems() {
    return items;
  }

  public void setItems(List<OrderItem> items) {
    this.items = items;
  }
 
  /**
   * Default constructor for Order.
   * Initializes order date to the current time, sets status to PENDING, 
   * and sets total price to 0.0.
   */
  public Order() {
    this.orderDate = LocalDateTime.now().toString();
    this.status = OrderStatus.PENDING;
    this.totalPrice = 0.0;
  }

  /**
   * Constructs an Order with a specified order date and list of order items.
   * Initializes the order status to PENDING and sets the total price to 0.0.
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
  
  public Order(String orderDate) {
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

  public void setStatus(OrderStatus status) {
    this.status = status;
  }
  
  //Add missing getter for status
  public OrderStatus getStatus() {
    return status;
  }
}
