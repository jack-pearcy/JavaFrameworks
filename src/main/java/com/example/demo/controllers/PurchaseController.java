package com.example.demo.controllers;

import com.example.demo.domain.Product;
import com.example.demo.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class PurchaseController {

    @Autowired
    private ProductRepository productRepo;

    // Get handler added
    @GetMapping("/product/buyNow")
    public String buyNowGet(@RequestParam(value = "productId", required = false) Long productId,
                            RedirectAttributes redirectAttrs) {
        if (productId == null) {
            return "redirect:/mainscreen";
        }
        return doPurchase(productId, redirectAttrs);
    }


    @PostMapping("/product/buyNow")
    public String buyNowPost(@RequestParam("productId") Long productId,
                             RedirectAttributes redirectAttrs) {
        return doPurchase(productId, redirectAttrs);
    }


    private String doPurchase(Long id, RedirectAttributes attrs) {
        Optional<Product> opt = productRepo.findById(id);
        if (opt.isEmpty()) {
            attrs.addFlashAttribute("error", "Product not found");
        } else {
            Product p = opt.get();
            if (p.getInv() <= 0) {
                attrs.addFlashAttribute("error",
                         p.getName() + " is out of stock");
            } else {
                p.setInv(p.getInv() - 1);
                productRepo.save(p);
                attrs.addFlashAttribute("message",
                        "Purchased " + p.getName() + " successfully!");
            }
        }
        return "redirect:/mainscreen";
    }
}
