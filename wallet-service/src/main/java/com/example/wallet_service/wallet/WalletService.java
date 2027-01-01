package com.example.wallet_service.wallet;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository,
                         TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Wallet deposit(Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Wallet not found"));
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    @Transactional
    public Transaction transfer(TransferRequest req) {
        if (req.fromWalletId().equals(req.toWalletId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cannot transfer to the same wallet");
        }

        // Same key sent twice: return the first result, do not move money again
        if (req.idempotencyKey() != null) {
            var existing = transactionRepository
                    .findByIdempotencyKey(req.idempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        // Lock wallets in a fixed order (smaller id first) to avoid deadlocks
        Long firstId = Math.min(req.fromWalletId(), req.toWalletId());
        Long secondId = Math.max(req.fromWalletId(), req.toWalletId());
        Wallet first = lockWallet(firstId);
        Wallet second = lockWallet(secondId);

        Wallet from = first.getId().equals(req.fromWalletId()) ? first : second;
        Wallet to = first.getId().equals(req.toWalletId()) ? first : second;

        if (from.getBalance().compareTo(req.amount()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(req.amount()));
        to.setBalance(to.getBalance().add(req.amount()));

        Transaction tx = new Transaction();
        tx.setFromWalletId(from.getId());
        tx.setToWalletId(to.getId());
        tx.setAmount(req.amount());
        tx.setStatus("COMPLETED");
        tx.setIdempotencyKey(req.idempotencyKey());
        return transactionRepository.save(tx);
    }

    @Transactional(readOnly = true)
    public List<Transaction> history(Long walletId) {
        if (!walletRepository.existsById(walletId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Wallet " + walletId + " not found");
        }
        return transactionRepository
                .findByFromWalletIdOrToWalletIdOrderByIdDesc(walletId, walletId);
    }

    private Wallet lockWallet(Long id) {
        return walletRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Wallet " + id + " not found"));
    }
}