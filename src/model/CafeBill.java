package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public final class CafeBill {
    private final long id;
    private final String userEmail;
    private final Timestamp createdAt;
    private final BigDecimal total;

    public CafeBill(long id, String userEmail, Timestamp createdAt, BigDecimal total) {
        this.id = id;
        this.userEmail = userEmail;
        this.createdAt = createdAt;
        this.total = total;
    }

    public long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public static final class Line {
        private final String itemName;
        private final String category;
        private final BigDecimal unitPrice;
        private final int quantity;

        public Line(String itemName, String category, BigDecimal unitPrice, int quantity) {
            if (itemName == null || itemName.trim().isEmpty()) {
                throw new IllegalArgumentException("Bill item name is required.");
            }
            if (unitPrice == null || unitPrice.signum() < 0 || quantity < 1) {
                throw new IllegalArgumentException("Bill item price and quantity must be valid.");
            }
            this.itemName = itemName;
            this.category = category;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public String getItemName() {
            return itemName;
        }

        public String getCategory() {
            return category;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
