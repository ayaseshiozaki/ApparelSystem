package com.example.apparelsystem.repository;

import com.example.apparelsystem.model.SaleDeleteLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaleDeleteLogRepository
        extends JpaRepository<SaleDeleteLog, Integer> {

    // 売上IDから削除履歴を検索
    List<SaleDeleteLog> findBySaleID(String saleID);

}