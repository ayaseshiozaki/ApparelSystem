package com.example.apparelsystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ZaikoController {

    // 在庫一覧表示（19）
    @GetMapping("/zaiko/ichiran")
    public String zaikoIchiran() {
        return "18-29-zaiko/19-zaikoitiranhyouzi";
    }

    // 在庫詳細表示（20）
    @GetMapping("/zaiko/shousai")
    public String zaikoShousai() {
        return "18-29-zaiko/20-zaikosyousaihyouzi";
    }

    // 在庫詳細修正画面（21）
    @GetMapping("/zaiko/shuusei")
    public String zaikoShuusei() {
        return "18-29-zaiko/21-zaikosyousaisyuusei";
    }

    // 在庫修正検索結果一覧画面（22）
    @GetMapping("/zaiko/shuusei/kensaku-kekka")
    public String zaikoShuuseiKensakuKekka() {
        return "18-29-zaiko/22-zaikosyuuseikennsakukekka";
    }

    // 在庫修正確認画面（23）
    @GetMapping("/zaiko/shuusei/kakunin")
    public String zaikoShuuseiKakunin() {
        return "18-29-zaiko/23-zaikosyuuseikakunin";
    }

    // 在庫修正完了画面（24）
    @GetMapping("/zaiko/shuusei/kanryou")
    public String zaikoShuuseiKanryou() {
        return "18-29-zaiko/24-zaikosyuuseikanryou";
    }

    // 発注処理（25）
    @GetMapping("/zaiko/hattyuu")
    public String hattyuu() {
        return "18-29-zaiko/25-hattyuusyori";
    }

    // 発注処理検索結果一覧画面（26）
    @GetMapping("/zaiko/hattyuu/kensaku-kekka")
    public String hattyuuKensakuKekka() {
        return "18-29-zaiko/26-hattyuusyorikennsakukekka";
    }

    // 発注処理実行画面（27）
    @GetMapping("/zaiko/hattyuu/jikkou")
    public String hattyuuJikkou() {
        return "18-29-zaiko/27-hattyuusyorizikkou";
    }

    // 発注処理確認画面（28）
    @GetMapping("/zaiko/hattyuu/kakunin")
    public String hattyuuKakunin() {
        return "18-29-zaiko/28-hattyuusyorikakunin";
    }

    // 発注処理完了画面（29）
    @GetMapping("/zaiko/hattyuu/kanryou")
    public String hattyuuKanryou() {
        return "18-29-zaiko/29-hattyuusyorikannryou";
    }
}