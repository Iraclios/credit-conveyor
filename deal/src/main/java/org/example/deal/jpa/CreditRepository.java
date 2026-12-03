package org.example.deal.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditRepository extends JpaRepository<Credit, UUID> {}
