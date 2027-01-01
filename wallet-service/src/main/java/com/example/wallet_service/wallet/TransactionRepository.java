package com.example.wallet_service.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    List<Transaction> findByFromWalletIdOrToWalletIdOrderByIdDesc(Long fromId, Long toId);
}