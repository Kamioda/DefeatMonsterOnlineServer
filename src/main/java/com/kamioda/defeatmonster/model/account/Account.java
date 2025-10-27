package com.kamioda.defeatmonster.model.account;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "account")
public class Account {
    @Id
    @Column(name = "ID", nullable = false, unique = true, length = 13)
    @Pattern(regexp = "^[1-9]\\d{12}")
    private String id;
    @Column(name = "UserName", nullable = false, columnDefinition = "TEXT")
    private String userName;
    @OneToMany(mappedBy = "account")
    private List<OIDCRecord> oidcRecords;
}
