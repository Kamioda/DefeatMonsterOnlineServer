package com.kamioda.defeatmonster.model.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oidcrecord")
public class OIDCRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "RecordID", nullable = false, unique = true, length = 36)
    private String recordId;
    @Column(name = "audience", nullable = false, length = 1024)
    private String audience;
    @Column(name = "issuer", nullable = false, length = 1024)
    private String issuer;
    @ManyToOne
    @JoinColumn(name = "account", referencedColumnName = "ID", nullable = false, foreignKey = @ForeignKey(name = "FK_OIDCRecord_Account"))
    private Account account;
}
