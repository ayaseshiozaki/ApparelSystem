package com.example.apparelsystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MenuController {

    // トップページ → ログイン画面
    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    // ログイン画面
    @GetMapping("/login")
    public String login() {
        return "01-login";
    }

    // メニュー画面
    @GetMapping("/index")
    public String index() {
        return "02-index";
    }

    // 売上管理
    @GetMapping("/uriage")
    public String uriage() {
        return "03-17-uriage/03-uriagekannri";
    }

    // 在庫管理
    @GetMapping("/zaiko")
    public String zaiko() {
        return "18-29-zaiko/18-zaikokannri";
    }

    // 仕入先管理
    @GetMapping("/siireasaki")
    public String siireasaki() {
        return "30-43-siiresaki/30-siiresaki_kannri";
    }

    // 在庫一覧表示
    @GetMapping("/zaiko/ichiran")
    public String zaikoIchiran() {
        return "18-29-zaiko/19-zaikoitiranhyouzi";
    }

    // 発注処理
    @GetMapping("/zaiko/hattyuu")
    public String hattyuu() {
        return "18-29-zaiko/25-hattyuusyori";
    }
}