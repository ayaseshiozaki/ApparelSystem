package com.example.apparelsystem.controller;

import com.example.apparelsystem.model.Product;
import com.example.apparelsystem.repository.ProductRepository;
import com.example.apparelsystem.repository.SupplierRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ProductController {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    public ProductController(ProductRepository productRepository, SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
    }

    // 既存の商品一覧表示 (http://localhost:8080/products)
    @GetMapping("/products")
    public String productList(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "product";
    }

    //商品管理メニュー画面(http://localhost:8080/products/menu)
    @GetMapping("/product/menu")
    public String showMenu(){
        return "44-X-shouhin/47-shouhin_kannri";
    }

    // --- 登録機能（44〜46） ---
    @GetMapping("/product/register")
    public String showRegisterForm(Model model) {
        Product product = new Product();
        product.setProductRegistrationDate(LocalDate.now());

        model.addAttribute("product", product);
        model.addAttribute("suppliers", supplierRepository.findAll());
        return "44-X-shouhin/44-shouhin_touroku";
    }

    @PostMapping("/product/confirm")
    public String confirmRegister(@ModelAttribute Product product, Model model) {
        model.addAttribute("product", product);
        return "44-X-shouhin/45-shouhin_touroku_kakunin";
    }

    @PostMapping("/product/complete")
    public String completeRegister(@ModelAttribute Product product) {
        productRepository.save(product);
        return "44-X-shouhin/46-shouhin_touroku_kanryou";
    }

    // --- 検索・修正機能（48〜52：フェーズ2） ---

    // ① 修正用 検索条件入力画面（48）を表示
    @GetMapping("/product/search")
    public String showSearchForm(Model model) {
        // 仕入れ先でも絞り込めるようにプルダウン用リストを渡す
        model.addAttribute("suppliers", supplierRepository.findAll());
        return "44-X-shouhin/48-shouhin_syuusei";
    }

    // ② 検索実行：条件を受け取り、検索結果一覧画面（49）を表示
    @GetMapping("/product/search/result")
    public String searchProducts(
            @RequestParam(name = "productID", defaultValue = "") String productID,
            @RequestParam(name = "supplierID", defaultValue = "") String supplierID,
            @RequestParam(name = "productName", defaultValue = "") String productName,
            @RequestParam(name = "itemCategory", defaultValue = "") String itemCategory,
            @RequestParam(name = "color", defaultValue = "") String color,
            @RequestParam(name = "size", defaultValue = "") String size,
            @RequestParam(name = "gender", defaultValue = "") String gender,
            @RequestParam(name = "targetSalesAgeGroup", defaultValue = "") String targetSalesAgeGroup,
            Model model) {

        List<Product> searchResults = productRepository.searchProducts(
                productID, supplierID, productName, itemCategory, color, size, gender, targetSalesAgeGroup
        );
        model.addAttribute("products", searchResults);
        return "44-X-shouhin/49-shouhin_syuusei_kennsaku_kekka";
    }

    // ③ 商品修正 入力画面（50）を表示
    @GetMapping("/product/edit")
    public String showEditForm(@RequestParam("id") String id, Model model) {
        Product product = productRepository.findById(id).orElse(new Product());
        model.addAttribute("product", product);
        model.addAttribute("suppliers", supplierRepository.findAll());
        return "44-X-shouhin/50-shouhin_syuusei_zikkou";
    }

    // ④ 商品修正 確認画面（51）を表示
    @PostMapping("/product/edit/confirm")
    public String confirmEdit(@ModelAttribute Product product, Model model) {
        model.addAttribute("product", product);
        return "44-X-shouhin/51-shouhin_syuusei_kakunin";
    }

    // ⑤ 商品修正 完了処理（52）：DBを上書き更新（UPDATE）
    @PostMapping("/product/edit/complete")
    public String completeEdit(@ModelAttribute Product product) {
        productRepository.save(product);
        return "44-X-shouhin/52-shouhin_syuusei_kanryou";
    }

    //①：削除用　検索条件入力画面(53)を　表示
    @GetMapping("/product/delete/search")
    public String showDeleteSearchForm(Model model){
        model.addAttribute("suppliers",supplierRepository.findAll());
        return "44-X-shouhin/53-shouhin_sakuzyo";
    }

    //②：削除用　検索結果一覧表示(44)を表示
    @GetMapping("/product/delete/search/result")
    public String searchDeleteProducts(
            @RequestParam(name = "productID",defaultValue = "") String productID,
            @RequestParam(name = "supplierID",defaultValue = "") String supplierID,
            @RequestParam(name = "productName", defaultValue = "") String productName,
            @RequestParam(name = "itemCategory", defaultValue = "") String itemCategory,
            @RequestParam(name = "color", defaultValue = "") String color,
            @RequestParam(name = "size", defaultValue = "") String size,
            @RequestParam(name = "gender", defaultValue = "") String gender,
            @RequestParam(name = "targetSalesAgeGroup", defaultValue = "") String targetSalesAgeGroup,
            Model model) {

        List<Product> searchResults = productRepository.searchProducts(
                productID, supplierID, productName, itemCategory, color, size, gender, targetSalesAgeGroup
        );
        model.addAttribute("products", searchResults);
        return "44-X-shouhin/54-shouhin_sakuzyo_kensaku_kekka";
    }
    // ③ 商品削除 確認画面（55）を表示
    @GetMapping("/product/delete/confirm")
    public String showDeleteConfirm(@RequestParam("id") String id, Model model) {
        Product product = productRepository.findById(id).orElse(null);
        model.addAttribute("product", product);
        return "44-X-shouhin/55-shouhin_sakuzyo_zikkou";
    }

    // ④ 商品削除 実行処理（56）：DBから削除して完了画面を表示
    @PostMapping("/product/delete/execute")
    public String executeDelete(@RequestParam("productID") String productID, Model model) {
        productRepository.deleteById(productID);
        model.addAttribute("deletedID", productID);
        return "44-X-shouhin/56-shouhin_sakuzyo_kanryou";
    }
}