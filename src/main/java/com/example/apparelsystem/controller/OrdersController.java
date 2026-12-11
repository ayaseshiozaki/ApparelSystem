package com.example.apparelsystem.controller;

import com.example.apparelsystem.model.Orders;
import com.example.apparelsystem.model.Product;
import com.example.apparelsystem.model.Supplier;
import com.example.apparelsystem.repository.OrdersRepository;
import com.example.apparelsystem.repository.ProductRepository;
import com.example.apparelsystem.repository.SupplierRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class OrdersController {

    private final OrdersRepository ordersRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    public OrdersController(OrdersRepository ordersRepository,
                            ProductRepository productRepository,
                            SupplierRepository supplierRepository) {
        this.ordersRepository = ordersRepository;
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
    }

    // 発注管理メニュー (http://localhost:8080/order/menu)
    @GetMapping("/order/menu")
    public String showMenu() {
        return "57-X-hattyuu/57-hattyuu_kanri";
    }

    // 発注一覧表示 (http://localhost:8080/orders)
    @GetMapping("/orders")
    public String showOrderList(Model model) {
        model.addAttribute("ordersList", ordersRepository.findAll());
        model.addAttribute("productMap", createProductNameMap());
        model.addAttribute("supplierMap", createSupplierNameMap());
        return "57-X-hattyuu/58-hattyuu_ichiran";
    }

    // ① 新規発注 入力画面 (http://localhost:8080/order/register)
    @GetMapping("/order/register")
    public String showRegisterForm(Model model) {
        Orders orders = new Orders();
        // 発注IDを自動採番してセット
        orders.setOrderID(generateNextOrderID());
        // 依頼日の初期値に今日の日付をセット
        orders.setRequestDate(LocalDate.now());

        model.addAttribute("orders", orders);
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("supplierMap", createSupplierNameMap());
        return "57-X-hattyuu/59-hattyuu_touroku";
    }

    // ② 新規発注 確認画面
    @PostMapping("/order/confirm")
    public String confirmRegister(@ModelAttribute Orders orders, Model model) {
        // 選択された商品IDから、紐づく仕入れ先IDを自動取得してセット（フールプルーフ）
        Product product = productRepository.findById(orders.getProductID()).orElse(null);
        String productName = "";
        String supplierName = "";

        if (product != null) {
            orders.setSupplierID(product.getSupplierID());
            productName = product.getProductName() + " [" + product.getColor() + " / " + product.getSize() + "]";

            Supplier supplier = supplierRepository.findById(product.getSupplierID()).orElse(null);
            if (supplier != null) {
                supplierName = supplier.getSupplierName();
            }
        }

        model.addAttribute("orders", orders);
        model.addAttribute("productName", productName);
        model.addAttribute("supplierName", supplierName);
        return "57-X-hattyuu/60-hattyuu_touroku_kakunin";
    }

    // ③ 新規発注 完了処理（DB保存）
    @PostMapping("/order/complete")
    public String completeRegister(@ModelAttribute Orders orders, Model model) {
        // 念のため保存直前にも仕入れ先IDを再確認してセット
        if (orders.getSupplierID() == null || orders.getSupplierID().isEmpty()) {
            productRepository.findById(orders.getProductID())
                    .ifPresent(p -> orders.setSupplierID(p.getSupplierID()));
        }
        ordersRepository.save(orders);
        model.addAttribute("savedOrderID", orders.getOrderID());
        return "57-X-hattyuu/61-hattyuu_touroku_kanryou";
    }

    // --- 検索・修正機能（62〜66） ---

    // ① 修正用 検索条件入力画面（62）を表示
    @GetMapping("/order/search")
    public String showSearchForm(Model model) {
        model.addAttribute("suppliers", supplierRepository.findAll());
        model.addAttribute("products", productRepository.findAll());
        return "57-X-hattyuu/62-hattyuu_syuusei";
    }

    // ② 検索結果一覧画面（63）を表示
    @GetMapping("/order/search/result")
    public String searchOrders(
            @RequestParam(name = "orderID", defaultValue = "") String orderID,
            @RequestParam(name = "supplierID", defaultValue = "") String supplierID,
            @RequestParam(name = "productID", defaultValue = "") String productID,
            Model model) {

        List<Orders> searchResults = ordersRepository.searchOrders(orderID, supplierID, productID);
        model.addAttribute("ordersList", searchResults);
        model.addAttribute("productMap", createProductNameMap());
        model.addAttribute("supplierMap", createSupplierNameMap());
        return "57-X-hattyuu/63-hattyuu_syuusei_kennsaku_kekka";
    }

    // ③ 発注修正 入力画面（64）を表示
    @GetMapping("/order/edit")
    public String showEditForm(@RequestParam("id") String id, Model model) {
        Orders orders = ordersRepository.findById(id).orElse(new Orders());
        model.addAttribute("orders", orders);
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("supplierMap", createSupplierNameMap());
        return "57-X-hattyuu/64-hattyuu_syuusei_zikkou";
    }

    // ④ 発注修正 確認画面（65）を表示
    @PostMapping("/order/edit/confirm")
    public String confirmEdit(@ModelAttribute Orders orders, Model model) {
        Product product = productRepository.findById(orders.getProductID()).orElse(null);
        String productName = "";
        String supplierName = "";

        if (product != null) {
            orders.setSupplierID(product.getSupplierID());
            productName = product.getProductName() + " [" + product.getColor() + " / " + product.getSize() + "]";

            Supplier supplier = supplierRepository.findById(product.getSupplierID()).orElse(null);
            if (supplier != null) {
                supplierName = supplier.getSupplierName();
            }
        }

        model.addAttribute("orders", orders);
        model.addAttribute("productName", productName);
        model.addAttribute("supplierName", supplierName);
        return "57-X-hattyuu/65-hattyuu_syuusei_kakunin";
    }

    // ⑤ 発注修正 完了処理（66）：DBを上書き更新
    @PostMapping("/order/edit/complete")
    public String completeEdit(@ModelAttribute Orders orders) {
        if (orders.getSupplierID() == null || orders.getSupplierID().isEmpty()) {
            productRepository.findById(orders.getProductID())
                    .ifPresent(p -> orders.setSupplierID(p.getSupplierID()));
        }
        ordersRepository.save(orders);
        return "57-X-hattyuu/66-hattyuu_syuusei_kanryou";
    }

    // --- 削除機能（67〜70） ---

    // ① 削除用 検索条件入力画面（67）を表示
    @GetMapping("/order/delete/search")
    public String showDeleteSearchForm(Model model) {
        model.addAttribute("suppliers", supplierRepository.findAll());
        model.addAttribute("products", productRepository.findAll());
        return "57-X-hattyuu/67-hattyuu_sakuzyo";
    }

    // ② 削除用 検索結果一覧画面（68）を表示
    @GetMapping("/order/delete/search/result")
    public String searchDeleteOrders(
            @RequestParam(name = "orderID", defaultValue = "") String orderID,
            @RequestParam(name = "supplierID", defaultValue = "") String supplierID,
            @RequestParam(name = "productID", defaultValue = "") String productID,
            Model model) {

        List<Orders> searchResults = ordersRepository.searchOrders(orderID, supplierID, productID);
        model.addAttribute("ordersList", searchResults);
        model.addAttribute("productMap", createProductNameMap());
        model.addAttribute("supplierMap", createSupplierNameMap());
        return "57-X-hattyuu/68-hattyuu_sakuzyo_kennsaku_kekka";
    }

    // ③ 発注削除 確認画面（69）を表示
    @GetMapping("/order/delete/confirm")
    public String showDeleteConfirm(@RequestParam("id") String id, Model model) {
        Orders orders = ordersRepository.findById(id).orElse(null);
        String productName = "";
        String supplierName = "";

        if (orders != null) {
            productName = createProductNameMap().getOrDefault(orders.getProductID(), "");
            supplierName = createSupplierNameMap().getOrDefault(orders.getSupplierID(), "");
        }

        model.addAttribute("orders", orders);
        model.addAttribute("productName", productName);
        model.addAttribute("supplierName", supplierName);
        return "57-X-hattyuu/69-hattyuu_sakuzyo_zikkou";
    }

    // ④ 発注削除 実行処理（70）：DBから削除して完了画面を表示（制約エラー対策あり）
    @PostMapping("/order/delete/execute")
    public String executeDelete(@RequestParam("orderID") String orderID, Model model) {
        try {
            ordersRepository.deleteById(orderID);
            model.addAttribute("deletedID", orderID);
            return "57-X-hattyuu/70-hattyuu_sakuzyo_kanryou";
        } catch (DataIntegrityViolationException e) {
            // 外部キー制約（在庫テーブルで参照中など）で削除できない場合、確認画面へ戻す
            Orders orders = ordersRepository.findById(orderID).orElse(null);
            String productName = "";
            String supplierName = "";

            if (orders != null) {
                productName = createProductNameMap().getOrDefault(orders.getProductID(), "");
                supplierName = createSupplierNameMap().getOrDefault(orders.getSupplierID(), "");
            }

            model.addAttribute("orders", orders);
            model.addAttribute("productName", productName);
            model.addAttribute("supplierName", supplierName);
            model.addAttribute("errorMessage", "この発注データ（" + orderID + "）は在庫データと紐づいているため削除できません。");
            return "57-X-hattyuu/69-hattyuu_sakuzyo_zikkou";
        }
    }

    // --- 補助メソッド ---

    // O0000001 形式で次の発注IDを自動生成する（O + 数字7桁）
    private String generateNextOrderID() {
        List<Orders> allOrders = ordersRepository.findAll();
        int maxNum = 0;
        for (Orders o : allOrders) {
            String id = o.getOrderID();
            // "O"から始まる8文字のIDを対象に最大値を探す
            if (id != null && id.startsWith("O") && id.length() == 8) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        // 最大値 + 1 を7桁ゼロ埋めして返す（例：O0000011）
        return String.format("O%07d", maxNum + 1);
    }

    // 画面表示用に「仕入れ先ID -> 仕入れ先名」の対応表を作る
    private Map<String, String> createSupplierNameMap() {
        Map<String, String> map = new HashMap<>();
        for (Supplier s : supplierRepository.findAll()) {
            map.put(s.getSupplierID(), s.getSupplierName());
        }
        return map;
    }

    // 画面表示用に「商品ID -> 商品名」の対応表を作る
    private Map<String, String> createProductNameMap() {
        Map<String, String> map = new HashMap<>();
        for (Product p : productRepository.findAll()) {
            map.put(p.getProductID(), p.getProductName() + " [" + p.getColor() + " / " + p.getSize() + "]");
        }
        return map;
    }
}