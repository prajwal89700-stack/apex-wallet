package com.prajwal.apexwallet.service;

import com.prajwal.apexwallet.entity.Wallet;
import com.prajwal.apexwallet.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public Wallet createWallet(String ownerName, BigDecimal initialBalance) {
        Wallet wallet = new Wallet(ownerName, initialBalance);
        return walletRepository.save(wallet);
    }
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }
}
