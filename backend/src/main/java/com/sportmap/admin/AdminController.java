package com.sportmap.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.sportmap.place.PlaceRepository;

/**
 * 管理後台首頁（工作包 K）。瀏覽器打開 http://localhost:8080/admin
 * Admin back-office home page (work package K).
 */
@Controller
public class AdminController {

    private final PlaceRepository placeRepository;

    public AdminController(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @GetMapping("/admin")
    public String index(Model model) {
        // 把地點數量交給網頁顯示 / Pass the place count to the page
        model.addAttribute("placeCount", placeRepository.count());
        return "admin/index";
    }
}
