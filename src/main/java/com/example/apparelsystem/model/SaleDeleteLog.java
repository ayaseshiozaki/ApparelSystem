package com.example.apparelsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "sale_delete_log")
public class SaleDeleteLog {

    // 削除履歴ID
    // AUTO_INCREMENTなのでDB側で自動採番
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LogID")
    private Integer logID;

    // 削除した売上ID
    @Column(
            name = "SaleID",
            length = 8,
            nullable = false
    )
    private String saleID;

    // 削除日時
    @Column(
            name = "DeletedAt",
            nullable = false
    )
    private LocalDateTime deletedAt;

    // 削除した人
    // 現在はログイン認証が未完成なのでnullでもOK
    @Column(
            name = "DeletedBy",
            length = 50
    )
    private String deletedBy;


    /**
     * JPAで必要な引数なしコンストラクタ
     */
    public SaleDeleteLog() {
    }


    /**
     * 削除履歴を登録するときに使用
     */
    public SaleDeleteLog(
            String saleID,
            LocalDateTime deletedAt,
            String deletedBy
    ) {
        this.saleID = saleID;
        this.deletedAt = deletedAt;
        this.deletedBy = deletedBy;
    }


    public Integer getLogID() {
        return logID;
    }

    public void setLogID(Integer logID) {
        this.logID = logID;
    }


    public String getSaleID() {
        return saleID;
    }

    public void setSaleID(String saleID) {
        this.saleID = saleID;
    }


    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public String getDeletedBy() {
        return deletedBy;
    }

    public void setDeletedBy(String deletedBy) {
        this.deletedBy = deletedBy;
    }
}