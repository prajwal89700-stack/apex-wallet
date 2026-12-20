package com.prajwal.apexwallet.controller;

import com.prajwal.apexwallet.dto.CreateWalletRequest;
import com.prajwal.apexwallet.entity.Wallet;
import com.prajwal.apexwallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.prajwal.apexwallet.dto.TransferRequest;
import com.prajwal.apexwallet.entity.Transaction;

import java.util.List;

@RestController
@RequestMapping("/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public Wallet createWallet(@Valid @RequestBody CreateWalletRequest request) {
        return walletService.createWallet(request.ownerName(), request.initialBalance());
    }

    @GetMapping
    public List<Wallet> getAllWallets() {
        return walletService.getAllWallets();
    }

    @PostMapping("/transfer")
    public void transfer(@Valid @RequestBody TransferRequest request, @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        walletService.transfer(request.fromWalletId(), request.toWalletId(), request.amount(),  idempotencyKey);
    }
    @GetMapping("/{id}")
    public Wallet getWalletById(@PathVariable Long id) {
        return walletService.getWalletById(id);
    }

    @GetMapping("/{id}/transactions")
    public List<Transaction> getTransactions(@PathVariable Long id) {
        return walletService.getTransactionsForWallet(id);
    }
}

