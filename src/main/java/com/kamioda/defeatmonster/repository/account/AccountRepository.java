package com.kamioda.defeatmonster.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kamioda.defeatmonster.model.account.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
}
