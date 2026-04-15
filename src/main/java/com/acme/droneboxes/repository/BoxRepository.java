package com.acme.droneboxes.repository;


import com.acme.droneboxes.model.Box;
import com.acme.droneboxes.model.BoxState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoxRepository extends JpaRepository<Box, Long> {
    Optional<Box> findByTxref(String txref);
    List<Box> findByState(BoxState state);
    boolean existsByTxref(String txref);
}
