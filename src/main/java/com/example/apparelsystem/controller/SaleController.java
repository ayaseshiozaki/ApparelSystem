package com.example.apparelsystem.controller;

import com.example.apparelsystem.model.Sale;
import com.example.apparelsystem.model.SaleDeleteLog;
import com.example.apparelsystem.repository.SaleRepository;
import com.example.apparelsystem.repository.SaleDeleteLogRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales")
public class SaleController {

    private final SaleRepository saleRepository;
    private final SaleDeleteLogRepository saleDeleteLogRepository;

    public SaleController(
            SaleRepository saleRepository,
            SaleDeleteLogRepository saleDeleteLogRepository) {

        this.saleRepository = saleRepository;
        this.saleDeleteLogRepository = saleDeleteLogRepository;
    }

    /**
     * 売上登録画面表示
     */
    @GetMapping("/new")
    public String showSaleForm(Model model) {

        model.addAttribute(
                "sales",
                saleRepository.findAll()
        );

        return "03-17-uriage/04-uriage_touroku";
    }

    /**
     * 売上登録
     */
    @PostMapping("/register")
    public String registerSale(
            @ModelAttribute Sale sale,
            RedirectAttributes redirectAttributes) {

        if (sale.getSaleID() == null
                || sale.getSaleID().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "売上IDを入力してください。"
            );

            return "redirect:/sales/new";
        }

        if (sale.getSaleID().length() > 8) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "売上IDは8文字以内で入力してください。"
            );

            return "redirect:/sales/new";
        }

        if (sale.getLineID() == null
                || sale.getLineID().isBlank()
                || sale.getAcceptanceID() == null
                || sale.getAcceptanceID().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "明細IDと受付IDを入力してください。"
            );

            return "redirect:/sales/new";
        }

        if (sale.getLineID().length() > 8
                || sale.getAcceptanceID().length() > 8) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "明細IDと受付IDは8文字以内で入力してください。"
            );

            return "redirect:/sales/new";
        }

        if (saleRepository.existsById(sale.getSaleID())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "この売上IDはすでに使用されています。"
            );

            return "redirect:/sales/new";
        }

        if (sale.getSaleDateAndTime() == null) {
            sale.setSaleDateAndTime(LocalDateTime.now());
        }

        // 新規登録なので削除フラグは0
        sale.setDeleteFlag(0);

        saleRepository.save(sale);

        redirectAttributes.addFlashAttribute(
                "message",
                "売上を登録しました。"
        );

        return "redirect:/sales/new";
    }

    /**
     * 売上一覧表示
     */
    @GetMapping("/list")
    public String listSales(Model model) {

        model.addAttribute(
                "sales",
                saleRepository.findAll()
        );

        return "03-17-uriage/04-uriage_touroku";
    }

    /**
     * 売上情報検索画面を表示
     */
    @GetMapping("/search-form")
    public String showSearchForm() {

        return "03-17-uriage/09-uriage_kensaku";
    }

    /**
     * 売上検索
     */
    @GetMapping("/search")
    public String searchSales(
            @RequestParam(required = false) String saleID,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (saleID == null || saleID.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "検索キーワードを入力してください。"
            );

            return "redirect:/sales/search-form";
        }

        List<Sale> sales =
                saleRepository.findBySaleIDContaining(
                        saleID.trim()
                );

        model.addAttribute(
                "sales",
                sales
        );

        return "03-17-uriage/13-uriage_syuusei_kennsaku_kekka";
    }

    /**
     * 修正画面表示
     */
    @GetMapping("/edit/{saleID}")
    public String editSale(
            @PathVariable String saleID,
            Model model) {

        Sale sale =
                saleRepository
                        .findById(saleID)
                        .orElse(null);

        model.addAttribute(
                "sale",
                sale
        );

        return "03-17-uriage/10-uriage_syuusei";
    }

    /**
     * 修正確認
     */
    @PostMapping("/confirm")
    public String confirmSale(
            @ModelAttribute Sale sale,
            Model model) {

        model.addAttribute(
                "sale",
                sale
        );

        return "03-17-uriage/11-uriage_syuusei_kakunin";
    }

    /**
     * 修正確認画面から修正入力画面へ戻る
     */
    @PostMapping("/edit-back")
    public String editBack(
            @ModelAttribute Sale sale,
            Model model) {

        model.addAttribute(
                "sale",
                sale
        );

        return "03-17-uriage/10-uriage_syuusei";
    }

    /**
     * 修正実行
     */
    @PostMapping("/update")
    public String updateSale(
            @ModelAttribute Sale sale,
            RedirectAttributes redirectAttributes) {

        saleRepository.save(sale);

        redirectAttributes.addFlashAttribute(
                "message",
                "売上情報を修正しました。"
        );

        return "redirect:/sales/complete";
    }

    /**
     * 修正完了画面
     */
    @GetMapping("/complete")
    public String complete() {

        return "03-17-uriage/06-uriage_syuusei_kanryou";
    }

    /**
     * 売上全件表示
     */
    @GetMapping("/search-all")
    public String searchAllSales(Model model) {

        model.addAttribute(
                "sales",
                saleRepository.findAll()
        );

        return "03-17-uriage/13-uriage_syuusei_kennsaku_kekka";
    }

    /**
     * 売上情報削除の検索画面を表示
     */
    @GetMapping("/delete-form")
    public String showDeleteForm() {

        return "03-17-uriage/07-uriage_sakuzyo";
    }

    /**
     * 削除対象の売上情報を検索
     */
    @GetMapping("/delete-search")
    public String searchSalesForDelete(

            @RequestParam(required = false) String saleID,
            @RequestParam(required = false) String lineID,
            @RequestParam(required = false) String saleDate,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) String ageGroup,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String paymentMethod,

            Model model) {

        LocalDateTime startDate = null;
        LocalDateTime endDate = null;

        // 販売日の検索範囲
        if (saleDate != null && !saleDate.isBlank()) {

            LocalDate date = LocalDate.parse(saleDate);

            startDate = date.atStartOfDay();
            endDate = date.plusDays(1).atStartOfDay();
        }

        // 空文字をnullに変換
        if (saleID != null && saleID.isBlank()) {
            saleID = null;
        }

        if (lineID != null && lineID.isBlank()) {
            lineID = null;
        }

        if (ageGroup != null && ageGroup.isBlank()) {
            ageGroup = null;
        }

        if (gender != null && gender.isBlank()) {
            gender = null;
        }

        if (paymentMethod != null && paymentMethod.isBlank()) {
            paymentMethod = null;
        }

        // DeleteFlag = 0 のデータが対象
        List<Sale> sales =
                saleRepository.searchSalesForDelete(
                        saleID,
                        lineID,
                        startDate,
                        endDate,
                        quantity,
                        ageGroup,
                        gender,
                        paymentMethod
                );

        model.addAttribute(
                "sales",
                sales
        );

        return "03-17-uriage/08-uriage_kensaku_kekka";
    }

    /**
     * 削除確認画面を表示
     */
    @GetMapping("/delete-confirm")
    public String showDeleteConfirm(
            @RequestParam("saleID") String saleID,
            Model model,
            RedirectAttributes redirectAttributes) {

        Sale sale =
                saleRepository
                        .findById(saleID)
                        .orElse(null);

        // 対象が存在しない
        if (sale == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "削除対象の売上情報が見つかりません。"
            );

            return "redirect:/sales/delete-form";
        }

        // すでに削除済み
        if (sale.getDeleteFlag() != null
                && sale.getDeleteFlag() == 1) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "この売上情報はすでに削除されています。"
            );

            return "redirect:/sales/delete-form";
        }

        model.addAttribute(
                "sale",
                sale
        );

        return "03-17-uriage/15-uriage_sakuzyo_kakunin";
    }

    /**
     * 売上情報を論理削除
     *
     * 実際にレコードをDELETEせず、
     * DeleteFlagを0から1へ変更する。
     *
     * 同時に削除履歴をsale_delete_logへ保存する。
     */
    @PostMapping("/delete")
    public String deleteSale(
            @RequestParam("saleID") String saleID,
            RedirectAttributes redirectAttributes) {

        Sale sale =
                saleRepository
                        .findById(saleID)
                        .orElse(null);

        // 対象が存在しない
        if (sale == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "削除対象の売上情報が見つかりません。"
            );

            return "redirect:/sales/delete-form";
        }

        // すでに削除済み
        if (sale.getDeleteFlag() != null
                && sale.getDeleteFlag() == 1) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "この売上情報はすでに削除されています。"
            );

            return "redirect:/sales/delete-form";
        }

        // 論理削除
        sale.setDeleteFlag(1);

        // 売上情報をDB更新
        saleRepository.save(sale);


        // ★ 削除履歴を作成
        SaleDeleteLog deleteLog =
                new SaleDeleteLog();

        // どの売上を削除したか
        deleteLog.setSaleID(
                sale.getSaleID()
        );

        // いつ削除したか
        deleteLog.setDeletedAt(
                LocalDateTime.now()
        );

        // 誰が削除したか
        // ログイン機能がまだないため一旦固定
        deleteLog.setDeletedBy(
                "未設定"
        );

        // ★ 削除履歴をDBへ保存
        saleDeleteLogRepository.save(
                deleteLog
        );


        redirectAttributes.addFlashAttribute(
                "message",
                "売上情報を削除しました。"
        );

        return "redirect:/sales/delete-complete";
    }

    /**
     * 売上情報削除完了画面
     */
    @GetMapping("/delete-complete")
    public String deleteComplete() {

        return "03-17-uriage/16-uriage_zyouhou_sakuzyo_kanryou";
    }
    /**
     * 2026年の月別売上集計画面
     */
    @GetMapping("/summary")
    public String showSalesSummary(Model model) {

        // 2026年の集計期間
        LocalDateTime start =
                LocalDateTime.of(2026, 1, 1, 0, 0);

        LocalDateTime end =
                LocalDateTime.of(2027, 1, 1, 0, 0);

        // DBから月別集計結果を取得
        List<Object[]> results =
                saleRepository.getMonthlySales(start, end);

        // 1月～12月の集計結果を格納
        long[] monthlySales = new long[12];

        for (Object[] row : results) {

            int month = ((Number) row[0]).intValue();
            long quantity = ((Number) row[1]).longValue();

            monthlySales[month - 1] = quantity;
        }

        // HTMLへ渡す
        model.addAttribute("monthlySales", monthlySales);

        return "03-17-uriage/17-uriagesyuukei";
    }
}