package omis.web;

import omis.domain.UserAccount;
import omis.service.OfferService;
import omis.service.AccountService;
import omis.storage.Data;
import omis.storage.OrderRepository;
import omis.storage.OfferRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.UUID;

@Controller
@RequestMapping("/seller")
public class SellerInterface {
    private final AccountService accounts;
    private final OfferService service;
    private final OfferRepository offers;
    private final OrderRepository orders;
    private final Data.Resources resources;
    private final Data.Models models;

    public SellerInterface(AccountService accounts, OfferService service, OfferRepository offers,
                               OrderRepository orders, Data.Resources resources, Data.Models models) {
        this.accounts = accounts;
        this.service = service;
        this.offers = offers;
        this.orders = orders;
        this.resources = resources;
        this.models = models;
    }

    @GetMapping
    public String showDashboard(Principal principal, Model model) {
        UserAccount seller = accounts.find(principal.getName());
        model.addAttribute("resources", resources.findByOwner(seller.getId()));
        model.addAttribute("offers", offers.findOffersByOwner(seller));
        return "seller";
    }

    @GetMapping("/resources/new")
    public String showResourceForm(Model model) {
        model.addAttribute("models", models.list());
        return "resource-form";
    }

    @PostMapping("/resources")
    public String connectResource(@RequestParam UUID modelId, @RequestParam int units,
                                  @RequestParam(defaultValue = "false") boolean allowed, Principal principal) {
        service.connectResource(accounts.find(principal.getName()), modelId, units, allowed);
        return "redirect:/seller";
    }

    @GetMapping("/offers/new")
    public String showOfferForm(Principal principal, Model model) {
        model.addAttribute("resources", resources.findByOwner(accounts.find(principal.getName()).getId()));
        return "offer-form";
    }

    @PostMapping("/offers")
    public String createOffer(@RequestParam UUID resourceId, @RequestParam int units,
                                     @RequestParam BigDecimal price, @RequestParam int days, Principal principal) {
        service.createOffer(accounts.find(principal.getName()), resourceId, units, price, days);
        return "redirect:/seller";
    }

    @GetMapping("/sales")
    public String showSales(Principal principal, Model model) {
        model.addAttribute("sales", orders.findBySeller(accounts.find(principal.getName())));
        return "sales";
    }
}
