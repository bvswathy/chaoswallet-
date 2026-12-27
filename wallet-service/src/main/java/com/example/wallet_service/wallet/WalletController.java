package com.example.wallet_service.wallet;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletRepository walletRepository;

    public WalletController(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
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
}