package com.stagefront.booking;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface InventoryRepository extends JpaRepository<Inventory,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select i from Inventory i where i.eventId=:id")
 Optional<Inventory> findLockedByEventId(@Param("id") Long id);
}
