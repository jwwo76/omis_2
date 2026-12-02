package omis.web;

import omis.domain.AccessOrder;
import omis.service.*;
import omis.storage.Data;
import omis.storage.OrderRepository;
import omis.storage.RequestRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.Clock;
import java.util.UUID;

@Controller
public class BuyerInterfaceWithRatings extends BuyerInterface {
    private final RatingService ratings;
    private final DisputeService disputes;

    public BuyerInterfaceWithRatings(AccountService accounts, OrderRepository orders, Clock clock,
                                        OfferCatalog catalog, PurchaseService purchases,
                                        RequestController requests, RequestRepository history,
                                        Data.Models models, SupportService cases,
                                        RatingService ratings, DisputeService disputes) {
        super(accounts, orders, clock, catalog, purchases, requests, history, models, cases);
        this.ratings = ratings;
        this.disputes = disputes;
    }

    @Override
    public String showOrder(AccessOrder order, Model model) {
        model.addAttribute("rating", ratings.findByOrder(order).orElse(null));
        return super.showOrder(order, model);
    }

    @PostMapping("/orders/{id}/rating")
    public String ratePurchase(@PathVariable UUID id, @RequestParam int score, Principal principal) {
        ratings.createRating(findOwnedOrder(id, principal), accounts.find(principal.getName()), score);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/dispute")
    public String openDispute(@PathVariable UUID id, @RequestParam String reason, Principal principal,
                              RedirectAttributes flash) {
        disputes.openDispute(findOwnedOrder(id, principal), reason);
        flash.addFlashAttribute("notice", "Спор открыт. Решение появится в разделе «Обращения».");
        return "redirect:/orders/" + id;
    }
}
