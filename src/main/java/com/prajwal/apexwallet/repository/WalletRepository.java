package com.prajwal.apexwallet.repository;

import com.prajwal.apexwallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

}
