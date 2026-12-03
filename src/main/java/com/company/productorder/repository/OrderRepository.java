package com.company.productorder.repository;

import com.company.productorder.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"user", "address"})
    Page<Order> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "address", "items", "items.product"})
    Optional<Order> findById(Long id);

    boolean existsByAddressId(Long addressId);
}