package com.example.demo.controllers;

import com.example.demo.domain.Part;
import com.example.demo.domain.Product;
import com.example.demo.service.PartService;
import com.example.demo.service.PartServiceImpl;
import com.example.demo.service.ProductService;
import com.example.demo.service.ProductServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 *
 */
@Controller
public class AddProductController {
    @Autowired
    private ApplicationContext context;
    private PartService partService;
    private List<Part> theParts;
    private static Product product1;
    private Product product;

    @GetMapping("/showFormAddProduct")
    public String showFormAddPart(Model theModel) {
        theModel.addAttribute("parts", partService.findAll());
        product = new Product();
        product1 = product;
        theModel.addAttribute("product", product);

        List<Part> availParts = new ArrayList<>();
        for (Part p : partService.findAll()) {
            if (!product.getParts().contains(p)) availParts.add(p);
        }
        theModel.addAttribute("availparts", availParts);
        theModel.addAttribute("assparts", product.getParts());
        return "productForm";
    }

    @PostMapping("/showFormAddProduct")
    public String submitForm(@Valid @ModelAttribute("product") Product product, BindingResult bindingResult, Model theModel) {
        theModel.addAttribute("product", product);


        if (bindingResult.hasErrors()) {

            ProductService productService = context.getBean(ProductServiceImpl.class);
            Product existingProd = null;
            try {
                existingProd = productService.findById((int) product.getId());
            } catch (Exception e) {
                System.out.println("Error Message " + e.getMessage());
            }
            theModel.addAttribute("parts", partService.findAll());
            List<Part> availParts = new ArrayList<>();
            for (Part p : partService.findAll()) {
                if (existingProd == null || !existingProd.getParts().contains(p)) {
                    availParts.add(p);
                }
            }
            theModel.addAttribute("availparts", availParts);
            theModel.addAttribute("assparts", existingProd != null ? existingProd.getParts() : product.getParts());
            return "productForm";
        }


        ProductService productService = context.getBean(ProductServiceImpl.class);
        Product existing = (product.getId() != 0) ? productService.findById((int) product.getId()) : null;

        int delta = (existing != null) ? product.getInv() - existing.getInv() : product.getInv();

        if (delta > 0) {

            for (Part p : (existing != null ? existing.getParts() : product.getParts())) {
                if (p.getInv() - delta < p.getMinInv()) {
                    bindingResult.rejectValue("inv",
                            "product.partMinInv",
                            "Cannot save: part “" + p.getName() + "” stock would drop below minimum of " + p.getMinInv());


                    theModel.addAttribute("parts", partService.findAll());
                    List<Part> availParts = new ArrayList<>();
                    for (Part part : partService.findAll()) {
                        if (!product.getParts().contains(part)) {
                            availParts.add(part);
                        }
                    }
                    theModel.addAttribute("availparts", availParts);
                    theModel.addAttribute("assparts", existing != null ? existing.getParts() : product.getParts());
                    return "productForm";
                }
            }
        }


        PartService partSvc = context.getBean(PartServiceImpl.class);
        if (existing != null && delta > 0) {
            for (Part p : existing.getParts()) {
                p.setInv(p.getInv() - delta);
                partSvc.save(p);
            }
        } else if (existing == null) {

            product.setInv(0);
        }

        productService.save(product);
        return "confirmationaddproduct";
    }

    @GetMapping("/showProductFormForUpdate")
    public String showProductFormForUpdate(@RequestParam("productID") int theId, Model theModel) {
        theModel.addAttribute("parts", partService.findAll());
        ProductService repo = context.getBean(ProductServiceImpl.class);
        Product theProduct = repo.findById(theId);
        product1 = theProduct;

        theModel.addAttribute("product", theProduct);
        theModel.addAttribute("assparts", theProduct.getParts());
        List<Part> availParts = new ArrayList<>();
        for (Part p : partService.findAll()) {
            if (!theProduct.getParts().contains(p)) availParts.add(p);
        }
        theModel.addAttribute("availparts", availParts);

        return "productForm";
    }

    @GetMapping("/deleteproduct")
    public String deleteProduct(@RequestParam("productID") int theId, Model theModel) {
        ProductService productService = context.getBean(ProductServiceImpl.class);
        Product product2 = productService.findById(theId);
        for (Part part : product2.getParts()) {
            part.getProducts().remove(product2);
            partService.save(part);
        }
        product2.getParts().removeAll(product2.getParts());
        productService.save(product2);
        productService.deleteById(theId);

        return "confirmationdeleteproduct";
    }

    public AddProductController(PartService partService) {
        this.partService = partService;
    }


    @GetMapping("/associatepart")
    public String associatePart(@Valid @RequestParam("partID") int theID, Model theModel) {

        if (product1.getName() == null) {
            return "saveproductscreen";
        } else {
            product1.getParts().add(partService.findById(theID));
            partService.findById(theID).getProducts().add(product1);
            ProductService productService = context.getBean(ProductServiceImpl.class);
            productService.save(product1);
            partService.save(partService.findById(theID));
            theModel.addAttribute("product", product1);
            theModel.addAttribute("assparts", product1.getParts());
            List<Part> availParts = new ArrayList<>();
            for (Part p : partService.findAll()) {
                if (!product1.getParts().contains(p)) availParts.add(p);
            }
            theModel.addAttribute("availparts", availParts);
            return "productForm";
        }

    }

    @GetMapping("/removepart")
    public String removePart(@RequestParam("partID") int theID, Model theModel) {
        theModel.addAttribute("product", product);

        product1.getParts().remove(partService.findById(theID));
        partService.findById(theID).getProducts().remove(product1);
        ProductService productService = context.getBean(ProductServiceImpl.class);
        productService.save(product1);
        partService.save(partService.findById(theID));
        theModel.addAttribute("product", product1);
        theModel.addAttribute("assparts", product1.getParts());
        List<Part> availParts = new ArrayList<>();
        for (Part p : partService.findAll()) {
            if (!product1.getParts().contains(p)) availParts.add(p);
        }
        theModel.addAttribute("availparts", availParts);
        return "productForm";
    }
}
