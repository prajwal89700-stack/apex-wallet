package com.prajwal.apexwallet.service;

import com.prajwal.apexwallet.entity.Wallet;
import com.prajwal.apexwallet.entity.User;
import com.prajwal.apexwallet.repository.IdempotencyKeyRepository;
import com.prajwal.apexwallet.repository.TransactionRepository;
import com.prajwal.apexwallet.repository.UserRepository;
import com.prajwal.apexwallet.repository.WalletRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private IdempotencyKeyRepository idempotencyKeyRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WalletService walletService;

    @BeforeEach
    void setUpSecurityContext() {
        var auth = new UsernamePasswordAuthenticationToken("prajwal", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void transfer_validRequest_updatesBalancesAndSavesLedger() {
        Wallet fromWallet = new Wallet("Prajwal", new BigDecimal("500.00"));
        fromWallet.setUser(new User("prajwal", "hashed"));
        Wallet toWallet =new Wallet("Sudeep", new BigDecimal("200.00"));
        when(walletRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(toWallet));
        when(idempotencyKeyRepository.existsById("key-1")).thenReturn(false);

        walletService.transfer(1L, 2L, new BigDecimal("100.00"), "key-1");

        assertEquals(0, fromWallet.getBalance().compareTo(new BigDecimal("400.00")));
        assertEquals(0, toWallet.getBalance().compareTo(new BigDecimal("300.00")));
        verify(transactionRepository, times(1)).save(any());
        verify(idempotencyKeyRepository, times(1)).save(any());
    }
    @Test
    void transfer_insufficientBalance_throwsExceptionAndDoesNotSave() {
        Wallet fromWallet = new Wallet("Prajwal", new BigDecimal("50.00"));
        fromWallet.setUser(new User("prajwal", "hashed"));
        Wallet toWallet = new Wallet("Sudeep", new BigDecimal("100.00"));
        when(walletRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(toWallet));
        when(idempotencyKeyRepository.existsById("key-2")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> walletService.transfer(1L, 2L, new BigDecimal("100.00"), "key-2"));
        assertEquals(0, fromWallet.getBalance().compareTo(new BigDecimal("50.00")));
        verify(idempotencyKeyRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transfer_sameWallet_throwsExceptionAndDoesNotSave() {
        assertThrows(IllegalArgumentException.class, () -> walletService.transfer(1L, 1L, new BigDecimal("100.00"), "key-3"));
        verify(walletRepository, never()).findByIdForUpdate(any());
        verify(transactionRepository, never()).save(any());
        verify(idempotencyKeyRepository, never()).save(any());
    }

    @Test
    void transfer_duplicateIdempotencyKey_skipsTransfer() {
        when(idempotencyKeyRepository.existsById("key-4")).thenReturn(true);
        walletService.transfer(1L, 2L, new BigDecimal("100.00"),"key-4");
        verify(walletRepository, never()).findByIdForUpdate(any());
        verify(transactionRepository, never()).save(any());
        verify(idempotencyKeyRepository, never()).save(any());
    }
    @Test
    void transfer_wrongOwner_throwsAccessDeniedAndDoesNotSave() {
        Wallet fromWallet = new Wallet("Sudeep", new BigDecimal("500.00"));
        fromWallet.setUser(new User("sudeep", "hashed"));
        Wallet toWallet = new Wallet("Prajwal", new BigDecimal("100.00"));
        when(walletRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fromWallet));
        when(walletRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(toWallet));
        when(idempotencyKeyRepository.existsById("key-5")).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                ()-> walletService.transfer(1L, 2L, new BigDecimal("100.00"), "key-5"));
        verify(transactionRepository, never()).save(any());
        verify(idempotencyKeyRepository, never()).save(any());
    }
}
