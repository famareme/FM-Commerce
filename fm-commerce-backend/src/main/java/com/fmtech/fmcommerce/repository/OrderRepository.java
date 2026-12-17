package com.fmtech.fmcommerce.repository;

import com.fmtech.fmcommerce.entity.Order;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

  List<Order> findByUserEmailOrderByOrderDateDesc(String email);

  Optional<Order> findByIdAndUserEmail(Long id, String email);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT o FROM Order o WHERE o.id = :id AND o.user.email = :email")
  Optional<Order> findByIdAndUserEmailWithLock(@Param("id") Long id, @Param("email") String email);

  @Query(
      """
      SELECT o.stripeSessionId
      FROM Order o
      WHERE o.id = :id
      AND o.user.email = :email
      """)
  Optional<String> findStripeSessionIdByIdAndUserEmail(
      @Param("id") Long id, @Param("email") String email);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT o FROM Order o WHERE o.id = :id")
  Optional<Order> findByIdWithLock(@Param("id") Long id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Order> findByStripeSessionId(String stripeSessionId);
}
