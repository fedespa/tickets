package com.ticket.app.modules.order.repository;

import com.ticket.app.modules.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

        Optional<Order> findByExternalReferenceId(String externalReferenceId);

}
