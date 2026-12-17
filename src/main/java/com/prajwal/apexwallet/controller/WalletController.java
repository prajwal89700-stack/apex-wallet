package com.prajwal.apexwallet.controller;

import com.prajwal.apexwallet.entity.Wallet;
import com.prajwal.apexwallet.service.WalletService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public Wallet createWallet(@RequestParam String ownerName, @RequestParam BigDecimal initialBalance) {
        return walletService.createWallet(ownerName, initialBalance);
    }

    @GetMapping
    public List<Wallet> getAllWallets() {
        return walletService.getAllWallets();
    }
}

