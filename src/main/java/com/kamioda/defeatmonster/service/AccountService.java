package com.kamioda.defeatmonster.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kamioda.defeatmonster.logic.UserIdGenerator;
import com.kamioda.defeatmonster.model.account.Account;
import com.kamioda.defeatmonster.model.account.OIDCRecord;
import com.kamioda.defeatmonster.repository.account.AccountRepository;
import com.kamioda.defeatmonster.repository.account.OIDCRecordRepository;

import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.JWTClaimsSet;

@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private OIDCRecordRepository oidcRecordRepository;
    @Autowired
    private UserIdGenerator userIdGenerator;

    public void createNew(String idToken, String userName) {
        String systemId = userIdGenerator.generate(UUID.randomUUID().toString().replace("-", ""));
        Account account = new Account(systemId, userName, null);
        accountRepository.save(account);
        SignedJWT jwt = SignedJWT.parse(idToken);
        JWTClaimsSet claims = jwt.getJWTClaimsSet();
        OIDCRecord oidcRec = new OIDCRecord(null, claims.getAudience().get(0), claims.getIssuer(), account);
        oidcRecordRepository.save(oidcRec);
    }
    public void appendOIDC(String id, String idToken) {
        Optional<Account> optAccount = accountRepository.findById(id);
        if (optAccount.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + id);
        }
        SignedJWT jwt = SignedJWT.parse(idToken);
        JWTClaimsSet claims = jwt.getJWTClaimsSet();
        OIDCRecord oidcRec = new OIDCRecord(null, claims.getAudience().get(0), claims.getIssuer(), optAccount.get());
        oidcRecordRepository.save(oidcRec);
    }
    public void update(String id, String userName) {
        Optional<Account> optAccount = accountRepository.findById(id);
        if (optAccount.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + id);
        }
        Account account = optAccount.get();
        Account updatedAccount = new Account(account.getId(), userName, account.getOidcRecords());
        accountRepository.save(updatedAccount);
    }
}
