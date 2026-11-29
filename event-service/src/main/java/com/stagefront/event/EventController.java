package com.stagefront.event;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/events")
public class EventController {
 private final EventRepository repo;
 public EventController(EventRepository repo){this.repo=repo;}
 @PostMapping public ResponseEntity<Event> create(@RequestBody Event event){
  if(event.getName()==null || event.getName().isBlank() || event.getTotalSeats()==null || event.getTotalSeats()<1) return ResponseEntity.badRequest().build();
  return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(event));
 }
 @GetMapping public List<Event> all(){return repo.findAll();}
 @GetMapping("/{id}") public ResponseEntity<Event> get(@PathVariable Long id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @PutMapping("/{id}") public ResponseEntity<Event> update(@PathVariable Long id,@RequestBody Event input){
  return repo.findById(id).map(e->{e.setName(input.getName());e.setVenue(input.getVenue());e.setEventDate(input.getEventDate());e.setTotalSeats(input.getTotalSeats());return ResponseEntity.ok(repo.save(e));}).orElse(ResponseEntity.notFound().build());
 }
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
}
