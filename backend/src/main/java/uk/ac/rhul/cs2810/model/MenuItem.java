package uk.ac.rhul.cs2810.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Represents a menu item in the restaurant's menu.
 * This class is mapped to the "menuitem" table in the database.
 */
@Entity
@Table(name = "menuitem")
public class MenuItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false, updatable = false)
  private Long id;


  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Category category;

  @Column(nullable = false)
  private double price;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(length = 255)
  private String filter;

  @Column(name = "quantity")
  private Integer quantity;

  @Column(name = "imageAddress")
  private String imageUrl;

  /**
   * Enum representing different menu item categories.
   */
  public enum Category {
    Mains, Drinks, Sides
  }

  /** Default constructor. */
  public MenuItem() {}

  /**
   * Constructs a MenuItem with the given parameters.
   *
   * @param name the name of the menu item
   * @param category the category of the menu item
   * @param price the price of the menu item
   * @param description a description of the menu item
   * @param filter dietary tags for filtering (e.g., vegetarian, gluten-free)
   * @param quantity the quantity of the menu item
   * @param imageUrl the imageUrl link for the menu item
   */
  public MenuItem(String name, Category category, double price, String description, String filter,
      Integer quantity, String imageUrl) {

    this.name = name;
    this.category = category;
    this.price = price;
    this.description = description;
    this.filter = filter;
    this.quantity = quantity;
    this.imageUrl = imageUrl;
  }

  /**
   * Constructs a MenuItem without a filter tag.
   *
   * @param name the name of the menu item
   * @param category the category of the menu item
   * @param price the price of the menu item
   * @param description a description of the menu item
   * @param quantity the quantity of menu item
   * @param imageUrl the imageUrl link for the menu item

   */
  public MenuItem(String name, Category category, double price, String description,
      Integer quantity, String imageUrl) {
    this(name, category, price, description, null, quantity, imageUrl);
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Category getCategory() {
    return category;
  }

  public void setCategory(Category category) {
    this.category = category;
  }

  public double getPrice() {
    return price;
  }

  public void setPrice(double price) {
    this.price = price;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getFilter() {
    return filter;
  }

  public void setFilter(String filter) {
    this.filter = filter;
  }

  /**
   * Decreasing the stock quantity of the menu item. 
   *
   * @param quantity the quantity 
   * @throws IllegalArgumentException if there isn't enough existing stock to be reduced.
   */

  public void decreaseStockQuantity(Integer quantity) {
    if (quantity > this.quantity) {
      throw new IllegalArgumentException("Stock's not available");
    }
    this.quantity -= quantity;
  }

  /**
   * Adding stock quantity to the current stock of menuitem.
   *
   * @param quantity the quantity
   */

  public void addStockQuantity(Integer quantity) {
    this.quantity += quantity;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    MenuItem menuItem = (MenuItem) o;
    return Double.compare(menuItem.price, price) == 0
            && Objects.equals(id, menuItem.id)
            && Objects.equals(name, menuItem.name)
            && category == menuItem.category
            && Objects.equals(description, menuItem.description)
          && Objects.equals(filter, menuItem.filter) 
          && Objects.equals(quantity, menuItem.quantity)
          && Objects.equals(imageUrl, menuItem.imageUrl);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, category, price, description, filter, quantity, imageUrl);
  }

  @Override
  public String toString() {
    return "MenuItem{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", category=" + category
            + ", price=" + price
            + ", description='" + description + '\''
            + ", filter='" + filter + '\''
            + ", quantity=" + quantity
            + ", imageUrl='" + imageUrl + '\''
            + '}';
  }

  /**
   * Gets stock quantity of menu item.
   *
   * @return quantity the quantity
   */
  public Integer getQuantity() {
    return quantity;
  }

  /**
   * Sets the stock quantity of menuitem. 
   * If quantity is trying to be set negative then throws exception.
   *
   * @param quantity the quantity
   * @throws IllegalArgumentException if the provided quantity is negative.
   */
  public void setQuantity(Integer quantity) {
    if (quantity < 0) {
      throw new IllegalArgumentException("Quantity cannot be set negative");
    }
    this.quantity = quantity;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  
}
