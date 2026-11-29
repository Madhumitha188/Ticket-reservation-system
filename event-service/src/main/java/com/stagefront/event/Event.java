package com.stagefront.event;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name; private String venue; private LocalDateTime eventDate; private Integer totalSeats;
 public Long getId(){return id;} public String getName(){return name;} public String getVenue(){return venue;}
 public LocalDateTime getEventDate(){return eventDate;} public Integer getTotalSeats(){return totalSeats;}
 public void setName(String v){name=v;} public void setVenue(String v){venue=v;} public void setEventDate(LocalDateTime v){eventDate=v;} public void setTotalSeats(Integer v){totalSeats=v;}
}
