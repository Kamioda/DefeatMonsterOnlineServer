package com.kamioda.defeatmonster.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kamioda.defeatmonster.model.account.OIDCRecord;

@Repository
public interface OIDCRecordRepository extends JpaRepository<OIDCRecord, String> {
}
