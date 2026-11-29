package com.stagefront.booking;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="ticket_bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long eventId; private String userId; private int quantity; private String status; private LocalDateTime createdAt;
 public Long getId(){return id;} public Long getEventId(){return eventId;} public String getUserId(){return userId;} public int getQuantity(){return quantity;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setEventId(Long v){eventId=v;} public void setUserId(String v){userId=v;} public void setQuantity(int v){quantity=v;} public void setStatus(String v){status=v;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
