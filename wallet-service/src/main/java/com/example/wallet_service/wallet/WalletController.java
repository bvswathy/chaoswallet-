package com.example.wallet_service.wallet;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletRepository walletRepository;
    private final WalletService walletService;

    public WalletController(WalletRepository walletRepository,
                            WalletService walletService) {
        this.walletRepository = walletRepository;
        this.walletService = walletService;
    }

    @PostMapping
    public Wallet create(@RequestBody Map<String, String> body) {
        Wallet wallet = new Wallet();
        wallet.setOwnerName(body.get("ownerName"));
        return walletRepository.save(wallet);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Wallet> get(@PathVariable Long id) {
        return walletRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/deposit")
    public Wallet deposit(@PathVariable Long id,
                          @Valid @RequestBody DepositRequest request) {
        return walletService.deposit(id, request.amount());
    }

    @PostMapping("/transfer")
    public Transaction transfer(@Valid @RequestBody TransferRequest request) {
        return walletService.transfer(request);
    }

    @GetMapping("/{id}/transactions")
    public List<Transaction> history(@PathVariable Long id) {
        return walletService.history(id);
    }
}