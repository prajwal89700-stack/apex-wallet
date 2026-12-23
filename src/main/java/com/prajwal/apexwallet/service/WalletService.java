package com.prajwal.apexwallet.service;

import com.prajwal.apexwallet.entity.IdempotencyKey;
import com.prajwal.apexwallet.entity.User;
import com.prajwal.apexwallet.entity.Wallet;
import com.prajwal.apexwallet.repository.IdempotencyKeyRepository;
import com.prajwal.apexwallet.repository.TransactionRepository;
import com.prajwal.apexwallet.repository.UserRepository;
import com.prajwal.apexwallet.repository.WalletRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.prajwal.apexwallet.entity.Transaction;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final UserRepository userRepository;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository, IdempotencyKeyRepository idempotencyKeyRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.userRepository = userRepository;
    }

    public Wallet createWallet(String ownerName, BigDecimal initialBalance) {
        User currentUser = userRepository.findByUsername(currentUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Wallet wallet = new Wallet(ownerName, initialBalance);
        wallet.setUser(currentUser);
        return walletRepository.save(wallet);
    }

    public List<Wallet> getAllWallets() {
        return walletRepository.findByUserUsername(currentUsername());
    }


    @Transactional
    public void transfer(Long fromWalletId, Long toWalletId, BigDecimal amount,String idempotencyKey) {
        if(idempotencyKey != null && !idempotencyKey.isBlank()) {
            if(idempotencyKeyRepository.existsById(idempotencyKey)){
                return;
            }
        }
        if (fromWalletId.equals(toWalletId)) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet");
        }
        Long firstId = Math.min(fromWalletId, toWalletId);
        Long secondId = Math.max(fromWalletId, toWalletId);
        Wallet firstWallet = walletRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new IllegalArgumentException("Source wallet not found"));
        Wallet secondWallet = walletRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new IllegalArgumentException("Destination wallet not found"));

        Wallet fromWallet = fromWalletId.equals(firstId) ? firstWallet : secondWallet;
        Wallet toWallet = fromWalletId.equals(firstId) ? secondWallet : firstWallet;

        verifyOwner(fromWallet);

        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        toWallet.setBalance(toWallet.getBalance().add(amount));

        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);
        if(idempotencyKey != null && !idempotencyKey.isBlank()) {
            idempotencyKeyRepository.save(new IdempotencyKey(idempotencyKey));
        }
        transactionRepository.save(new Transaction(fromWalletId, toWalletId, amount));
    }

    public Wallet getWalletById(Long id) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        verifyOwner(wallet);
        return wallet;
    }
    public List<Transaction> getTransactionsForWallet(Long walletId) {
        getWalletById(walletId);
        return transactionRepository.findByFromWalletIdOrToWalletIdOrderByCreatedAtDesc(walletId, walletId);
    }

    private String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private void verifyOwner(Wallet wallet) {
        if(wallet.getUser()==null || !wallet.getUser().getUsername().equals(currentUsername())) {
            throw new AccessDeniedException("You do not own this wallet");
        }
    }
}