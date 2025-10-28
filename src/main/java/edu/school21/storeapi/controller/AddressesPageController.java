package edu.school21.storeapi.controller;

import edu.school21.storeapi.repository.AddressRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/addresses")
@AllArgsConstructor
public class AddressesPageController {
    final private AddressRepository addressRepository;

    @GetMapping
    public String addressPage(Model model) {
        model.addAttribute("addresses_amount", addressRepository.count());
        return "addresses";
    }
}
