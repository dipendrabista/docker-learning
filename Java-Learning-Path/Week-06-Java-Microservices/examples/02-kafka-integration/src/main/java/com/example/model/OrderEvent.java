package com.example.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OrderEvent {
    
    public enum EventType {
        ORDER_CREATED,
        ORDER_UPDATED,
        ORDER_CONFIRMED,
        ORDER_SHIPPED,
        ORDER_DELIVERED,
        ORDER_CANCELLED,
        ORDER_REFUNDED
    }
    
    public enum OrderStatus {
        PENDING,
        CONFIRMED,
        PROCESSING,
        SHIPPED,
        DELIVERED,
        CANCELLED,
        REFUNDED
    }
    
    @JsonProperty("eventId")
    private String eventId;
    
    @JsonProperty("eventType")
    private EventType eventType;
    
    @JsonProperty("orderId")
    private String orderId;
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("orderStatus")
    private OrderStatus orderStatus;
    
    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
    
    @JsonProperty("currency")
    private String currency;
    
    @JsonProperty("items")
    private List<OrderItem> items;
    
    @JsonProperty("shippingAddress")
    private Address shippingAddress;
    
    @JsonProperty("billingAddress")
    private Address billingAddress;
    
    @JsonProperty("paymentMethod")
    private String paymentMethod;
    
    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    @JsonProperty("version")
    private Long version;
    
    @JsonProperty("correlationId")
    private String correlationId;
    
    @JsonProperty("source")
    private String source;
    
    @JsonProperty("metadata")
    private OrderMetadata metadata;
    
    // Constructors
    public OrderEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
        this.version = 1L;
        this.source = "order-service";
    }
    
    public OrderEvent(EventType eventType, String orderId, String userId) {
        this();
        this.eventType = eventType;
        this.orderId = orderId;
        this.userId = userId;
    }
    
    // Factory methods
    public static OrderEvent orderCreated(String orderId, String userId, BigDecimal totalAmount, 
                                         List<OrderItem> items, Address shippingAddress) {
        OrderEvent event = new OrderEvent(EventType.ORDER_CREATED, orderId, userId);
        event.setOrderStatus(OrderStatus.PENDING);
        event.setTotalAmount(totalAmount);
        event.setCurrency("USD");
        event.setItems(items);
        event.setShippingAddress(shippingAddress);
        return event;
    }
    
    public static OrderEvent orderConfirmed(String orderId, String userId, String paymentMethod) {
        OrderEvent event = new OrderEvent(EventType.ORDER_CONFIRMED, orderId, userId);
        event.setOrderStatus(OrderStatus.CONFIRMED);
        event.setPaymentMethod(paymentMethod);
        return event;
    }
    
    public static OrderEvent orderShipped(String orderId, String userId, String trackingNumber) {
        OrderEvent event = new OrderEvent(EventType.ORDER_SHIPPED, orderId, userId);
        event.setOrderStatus(OrderStatus.SHIPPED);
        if (event.metadata == null) {
            event.metadata = new OrderMetadata();
        }
        event.metadata.setTrackingNumber(trackingNumber);
        return event;
    }
    
    public static OrderEvent orderCancelled(String orderId, String userId, String reason) {
        OrderEvent event = new OrderEvent(EventType.ORDER_CANCELLED, orderId, userId);
        event.setOrderStatus(OrderStatus.CANCELLED);
        if (event.metadata == null) {
            event.metadata = new OrderMetadata();
        }
        event.metadata.setCancellationReason(reason);
        return event;
    }
    
    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public OrderStatus getOrderStatus() { return orderStatus; }
    public void setOrderStatus(OrderStatus orderStatus) { this.orderStatus = orderStatus; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    
    public Address getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(Address shippingAddress) { this.shippingAddress = shippingAddress; }
    
    public Address getBillingAddress() { return billingAddress; }
    public void setBillingAddress(Address billingAddress) { this.billingAddress = billingAddress; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public OrderMetadata getMetadata() { return metadata; }
    public void setMetadata(OrderMetadata metadata) { this.metadata = metadata; }
    
    // Helper methods
    public boolean isTerminalState() {
        return orderStatus == OrderStatus.DELIVERED || 
               orderStatus == OrderStatus.CANCELLED || 
               orderStatus == OrderStatus.REFUNDED;
    }
    
    public String getPartitionKey() {
        return userId; // Partition by user to maintain order within user's events
    }
    
    @Override
    public String toString() {
        return "OrderEvent{" +
            "eventId='" + eventId + '\'' +
            ", eventType=" + eventType +
            ", orderId='" + orderId + '\'' +
            ", userId='" + userId + '\'' +
            ", orderStatus=" + orderStatus +
            ", totalAmount=" + totalAmount +
            ", timestamp=" + timestamp +
            '}';
    }
    
    // Nested classes
    public static class OrderItem {
        @JsonProperty("productId")
        private String productId;
        
        @JsonProperty("productName")
        private String productName;
        
        @JsonProperty("quantity")
        private Integer quantity;
        
        @JsonProperty("unitPrice")
        private BigDecimal unitPrice;
        
        @JsonProperty("totalPrice")
        private BigDecimal totalPrice;
        
        // Constructors
        public OrderItem() {}
        
        public OrderItem(String productId, String productName, Integer quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        
        // Getters and Setters
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        
        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    }
    
    public static class Address {
        @JsonProperty("street")
        private String street;
        
        @JsonProperty("city")
        private String city;
        
        @JsonProperty("state")
        private String state;
        
        @JsonProperty("zipCode")
        private String zipCode;
        
        @JsonProperty("country")
        private String country;
        
        // Constructors
        public Address() {}
        
        public Address(String street, String city, String state, String zipCode, String country) {
            this.street = street;
            this.city = city;
            this.state = state;
            this.zipCode = zipCode;
            this.country = country;
        }
        
        // Getters and Setters
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
        
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        
        public String getState() { return state; }
        public void setState(String state) { this.state = state; }
        
        public String getZipCode() { return zipCode; }
        public void setZipCode(String zipCode) { this.zipCode = zipCode; }
        
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }
    
    public static class OrderMetadata {
        @JsonProperty("trackingNumber")
        private String trackingNumber;
        
        @JsonProperty("estimatedDeliveryDate")
        private LocalDateTime estimatedDeliveryDate;
        
        @JsonProperty("cancellationReason")
        private String cancellationReason;
        
        @JsonProperty("refundAmount")
        private BigDecimal refundAmount;
        
        @JsonProperty("notes")
        private String notes;
        
        // Getters and Setters
        public String getTrackingNumber() { return trackingNumber; }
        public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
        
        public LocalDateTime getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
        public void setEstimatedDeliveryDate(LocalDateTime estimatedDeliveryDate) { 
            this.estimatedDeliveryDate = estimatedDeliveryDate; 
        }
        
        public String getCancellationReason() { return cancellationReason; }
        public void setCancellationReason(String cancellationReason) { 
            this.cancellationReason = cancellationReason; 
        }
        
        public BigDecimal getRefundAmount() { return refundAmount; }
        public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}
