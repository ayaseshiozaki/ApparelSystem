package com.example.apparelsystem.repository;

import com.example.apparelsystem.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, String> {

    /**
     * 売上ID部分一致検索
     */
    List<Sale> findBySaleIDContaining(String saleID);

    /**
     * 明細ID部分一致検索
     */
    List<Sale> findByLineIDContaining(String lineID);

    /**
     * 年代検索
     */
    List<Sale> findByBuyersAgeGroup(String buyersAgeGroup);

    /**
     * 性別検索
     */
    List<Sale> findByBuyersGender(String buyersGender);

    /**
     * 支払方法検索
     */
    List<Sale> findByPaymentMethod(String paymentMethod);

    /**
     * 指定期間の売上検索
     */
    @Query("""
        SELECT s
        FROM Sale s
        WHERE s.saleDateAndTime >= :start
          AND s.saleDateAndTime < :end
        """)
    List<Sale> findSalesBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 売上数量合計
     */
    @Query("""
        SELECT SUM(s.quantity)
        FROM Sale s
        """)
    Long getTotalSalesQuantity();

    /**
     * 指定期間の売上数量合計
     */
    @Query("""
        SELECT SUM(s.quantity)
        FROM Sale s
        WHERE s.saleDateAndTime >= :start
          AND s.saleDateAndTime < :end
        """)
    Long getSalesQuantityBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 削除されていない売上を全件取得
     */
    List<Sale> findByDeleteFlag(Integer deleteFlag);

    /**
     * 売上IDと削除フラグで検索
     */
    List<Sale> findBySaleIDContainingAndDeleteFlag(
            String saleID,
            Integer deleteFlag
    );

    /**
     * 削除用：複数条件で売上情報を検索
     * DeleteFlag = 0 のデータのみ取得
     */
    @Query("""
        SELECT s
        FROM Sale s
        WHERE s.deleteFlag = 0

          AND (:saleID IS NULL OR :saleID = ''
               OR s.saleID LIKE CONCAT('%', :saleID, '%'))

          AND (:lineID IS NULL OR :lineID = ''
               OR s.lineID LIKE CONCAT('%', :lineID, '%'))

          AND (:startDate IS NULL
               OR s.saleDateAndTime >= :startDate)

          AND (:endDate IS NULL
               OR s.saleDateAndTime < :endDate)

          AND (:quantity IS NULL
               OR s.quantity = :quantity)

          AND (:ageGroup IS NULL OR :ageGroup = ''
               OR s.buyersAgeGroup = :ageGroup)

          AND (:gender IS NULL OR :gender = ''
               OR s.buyersGender = :gender)

          AND (:paymentMethod IS NULL OR :paymentMethod = ''
               OR s.paymentMethod = :paymentMethod)
        """)
    List<Sale> searchSalesForDelete(
            @Param("saleID") String saleID,
            @Param("lineID") String lineID,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("quantity") Integer quantity,
            @Param("ageGroup") String ageGroup,
            @Param("gender") String gender,
            @Param("paymentMethod") String paymentMethod
    );

    /**
     * 月別売上数量を集計
     * 削除済みの売上は除外する
     */
    @Query("""
        SELECT MONTH(s.saleDateAndTime),
               SUM(s.quantity)
        FROM Sale s
        WHERE s.saleDateAndTime >= :start
          AND s.saleDateAndTime < :end
          AND s.deleteFlag = 0
        GROUP BY MONTH(s.saleDateAndTime)
        ORDER BY MONTH(s.saleDateAndTime)
        """)
    List<Object[]> getMonthlySales(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 月別売上金額を集計
     *
     * sale.Quantity × inventory.SellingPrice
     * を月ごとに合計する。
     *
     * 削除済みの売上は除外する。
     *
     * 戻り値：
     * [0] 月（1～12）
     * [1] 売上金額
     */
    @Query(value = """
        SELECT
            MONTH(s.SaleDateAndTime) AS SaleMonth,
            SUM(s.Quantity * i.SellingPrice) AS TotalAmount
        FROM sale s
        JOIN inventory i
            ON s.AcceptanceID = i.AcceptanceID
        WHERE s.SaleDateAndTime >= :start
          AND s.SaleDateAndTime < :end
          AND s.DeleteFlag = 0
        GROUP BY MONTH(s.SaleDateAndTime)
        ORDER BY SaleMonth
        """, nativeQuery = true)
    List<Object[]> getMonthlySalesAmount(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 売れ筋商品TOP10
     *
     * 商品ID・商品名・色・サイズ・販売数量を取得
     * 期間指定にも対応
     *
     * 戻り値：
     * [0] 商品ID
     * [1] 商品名
     * [2] 色
     * [3] サイズ
     * [4] 販売数量
     */
    @Query(value = """
        SELECT
            i.ProductID,
            p.productName,
            p.color,
            p.size,
            SUM(s.Quantity) AS TotalQuantity
        FROM sale s
        JOIN inventory i
            ON s.AcceptanceID = i.AcceptanceID
        JOIN product p
            ON i.ProductID = p.ProductID
        WHERE s.SaleDateAndTime >= :start
          AND s.SaleDateAndTime < :end
          AND s.DeleteFlag = 0
        GROUP BY
            i.ProductID,
            p.productName,
            p.color,
            p.size
        ORDER BY TotalQuantity DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> getTop10Products(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 死に筋商品ワースト10
     *
     * 商品ID・商品名・色・サイズ・販売数量を取得
     * 売上0件の商品も含める
     * 期間指定にも対応
     *
     * 戻り値：
     * [0] 商品ID
     * [1] 商品名
     * [2] 色
     * [3] サイズ
     * [4] 販売数量
     */
    @Query(value = """
        SELECT
            p.ProductID,
            p.productName,
            p.color,
            p.size,
            COALESCE(SUM(s.Quantity), 0) AS TotalQuantity
        FROM product p
        LEFT JOIN inventory i
            ON p.ProductID = i.ProductID
        LEFT JOIN sale s
            ON i.AcceptanceID = s.AcceptanceID
            AND s.SaleDateAndTime >= :start
            AND s.SaleDateAndTime < :end
            AND s.DeleteFlag = 0
        GROUP BY
            p.ProductID,
            p.productName,
            p.color,
            p.size
        ORDER BY TotalQuantity ASC, p.ProductID ASC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> getWorst10Products(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 独自集計①
     * 販売対象年代と実際の購入者年代の一致率
     *
     * 戻り値：
     * [0] 商品ID
     * [1] 商品名
     * [2] 想定年代コード
     * [3] 総販売数量
     * [4] 一致数量
     * [5] 一致率（%）
     */
    @Query(value = """
        SELECT
            t.ProductID,
            t.productName,
            t.targetSalesAgeGroup,
            t.TotalQuantity,
            t.MatchedQuantity,

            ROUND(
                t.MatchedQuantity * 100.0 /
                NULLIF(t.TotalQuantity, 0),
                1
            ) AS MatchRate

        FROM (
            SELECT
                p.ProductID,
                p.productName,
                p.targetSalesAgeGroup,

                SUM(s.Quantity) AS TotalQuantity,

                SUM(
                    CASE
                        WHEN p.targetSalesAgeGroup = '10'
                             AND s.BuyersAgeGroup = '1'
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup IN ('20', '20代')
                             AND s.BuyersAgeGroup = '2'
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '30'
                             AND s.BuyersAgeGroup = '3'
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '40'
                             AND s.BuyersAgeGroup = '4'
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '50'
                             AND s.BuyersAgeGroup = '5'
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '1A'
                             AND s.BuyersAgeGroup IN ('1', '2')
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '2A'
                             AND s.BuyersAgeGroup IN ('2', '3')
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '3A'
                             AND s.BuyersAgeGroup IN ('3', '4')
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = '4A'
                             AND s.BuyersAgeGroup IN ('4', '5')
                        THEN s.Quantity

                        WHEN p.targetSalesAgeGroup = 'FF'
                        THEN s.Quantity

                        ELSE 0
                    END
                ) AS MatchedQuantity

            FROM sale s

            JOIN inventory i
                ON s.AcceptanceID = i.AcceptanceID

            JOIN product p
                ON i.ProductID = p.ProductID

            WHERE s.DeleteFlag = 0
              AND s.SaleDateAndTime >= :start
              AND s.SaleDateAndTime < :end

            GROUP BY
                p.ProductID,
                p.productName,
                p.targetSalesAgeGroup
        ) t

        ORDER BY t.ProductID
        """, nativeQuery = true)
    List<Object[]> getTargetAgeMatchRates(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /**
     * 独自集計②
     * 時間帯別売上分析
     *
     * 戻り値：
     * [0] 時間帯（0～6）
     * [1] 売上件数
     * [2] 販売数量
     * [3] 売上金額
     */
    @Query(value = """
    SELECT
        CASE
            WHEN HOUR(s.SaleDateAndTime) BETWEEN 0 AND 5 THEN 0
            WHEN HOUR(s.SaleDateAndTime) BETWEEN 6 AND 8 THEN 1
            WHEN HOUR(s.SaleDateAndTime) BETWEEN 9 AND 11 THEN 2
            WHEN HOUR(s.SaleDateAndTime) BETWEEN 12 AND 14 THEN 3
            WHEN HOUR(s.SaleDateAndTime) BETWEEN 15 AND 17 THEN 4
            WHEN HOUR(s.SaleDateAndTime) BETWEEN 18 AND 20 THEN 5
            ELSE 6
        END AS TimeSlot,

        COUNT(*) AS SaleCount,

        COALESCE(SUM(s.Quantity), 0) AS TotalQuantity,

        COALESCE(SUM(s.Quantity * i.SellingPrice), 0) AS TotalAmount

    FROM sale s

    JOIN inventory i
        ON s.AcceptanceID = i.AcceptanceID

    WHERE s.SaleDateAndTime >= :start
      AND s.SaleDateAndTime < :end
      AND s.DeleteFlag = 0

    GROUP BY TimeSlot
    ORDER BY TimeSlot
    """, nativeQuery = true)
    List<Object[]> getSalesByTimeSlot(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

}