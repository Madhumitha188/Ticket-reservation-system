package com.stagefront.booking;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/bookings")
public class BookingController {
 private final BookingRepository bookings; private final InventoryRepository inventory;
 public BookingController(BookingRepository b,InventoryRepository i){bookings=b;inventory=i;}
 public record InventoryRequest(Long eventId,Integer totalSeats){}
 public record BookingRequest(Long eventId,String userId,Integer quantity){}
 @PostMapping("/inventory") public ResponseEntity<?> createInventory(@RequestBody InventoryRequest r){
  if(r.eventId()==null || r.totalSeats()==null || r.totalSeats()<1)return ResponseEntity.badRequest().body(Map.of("error","eventId and positive totalSeats are required"));
  if(inventory.existsById(r.eventId()))return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","Inventory already exists"));
  inventory.save(new Inventory(r.eventId(),r.totalSeats())); return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Inventory created","eventId",r.eventId(),"availableSeats",r.totalSeats()));
 }
 @GetMapping("/inventory/{eventId}") public ResponseEntity<?> getInventory(@PathVariable Long eventId){
  return inventory.findById(eventId).<ResponseEntity<?>>map(i->ResponseEntity.ok(Map.of("eventId",i.getEventId(),"totalSeats",i.getTotalSeats(),"availableSeats",i.getAvailableSeats()))).orElse(ResponseEntity.notFound().build());
 }
 @PostMapping @Transactional public ResponseEntity<?> book(@RequestBody BookingRequest r){
  if(r.eventId()==null || r.userId()==null || r.userId().isBlank() || r.quantity()==null || r.quantity()<1)return ResponseEntity.badRequest().body(Map.of("error","eventId, userId and positive quantity are required"));
  Inventory inv=inventory.findLockedByEventId(r.eventId()).orElse(null);
  if(inv==null)return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Inventory not found; initialize inventory first"));
  if(inv.getAvailableSeats()<r.quantity())return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","Not enough seats available","availableSeats",inv.getAvailableSeats()));
  inv.setAvailableSeats(inv.getAvailableSeats()-r.quantity());
  Booking b=new Booking(); b.setEventId(r.eventId());b.setUserId(r.userId());b.setQuantity(r.quantity());b.setStatus("CONFIRMED");b.setCreatedAt(LocalDateTime.now());
  bookings.save(b);
  return ResponseEntity.status(HttpStatus.CREATED).body(b);
 }
 @GetMapping public List<Booking> all(){return bookings.findAll();}
 @GetMapping("/{id}") public ResponseEntity<Booking> get(@PathVariable Long id){return bookings.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @DeleteMapping("/{id}") @Transactional public ResponseEntity<?> cancel(@PathVariable Long id){
  Booking b=bookings.findById(id).orElse(null); if(b==null)return ResponseEntity.notFound().build();
  if(!"CONFIRMED".equals(b.getStatus()))return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","Booking is already cancelled"));
  Inventory inv=inventory.findLockedByEventId(b.getEventId()).orElse(null);
  if(inv==null)return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","Inventory record missing"));
  inv.setAvailableSeats(Math.min(inv.getTotalSeats(),inv.getAvailableSeats()+b.getQuantity()));
  b.setStatus("CANCELLED"); bookings.save(b);
  return ResponseEntity.ok(Map.of("message","Booking cancelled","bookingId",id));
 }
}
