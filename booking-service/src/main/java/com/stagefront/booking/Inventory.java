package com.stagefront.booking;
import jakarta.persistence.*;
@Entity
@Table(name="event_inventory")
public class Inventory {
 @Id private Long eventId;
 private int totalSeats; private int availableSeats;
 protected Inventory(){}
 public Inventory(Long eventId,int total){this.eventId=eventId;this.totalSeats=total;this.availableSeats=total;}
 public Long getEventId(){return eventId;} public int getTotalSeats(){return totalSeats;} public int getAvailableSeats(){return availableSeats;}
 public void setTotalSeats(int v){totalSeats=v;} public void setAvailableSeats(int v){availableSeats=v;}
}
