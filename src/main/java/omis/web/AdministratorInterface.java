package omis.web;

import omis.domain.CheckResult;
import omis.service.SupportService;
import omis.service.OfferService;
import omis.storage.OfferRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

public class AdministratorInterface {
    protected final SupportService cases;
    private final OfferRepository offers;
    private final OfferService offerService;

    public AdministratorInterface(SupportService cases, OfferRepository offers,
                                   OfferService offerService) {
        this.cases = cases;
        this.offers = offers;
        this.offerService = offerService;
    }

    @GetMapping("/admin")
    public String showPendingOffers(Model model) {
        model.addAttribute("offers", offers.findPendingReview());
        return "admin-offers";
    }

    @PostMapping("/admin/offers/{id}/review")
    public String reviewOffer(@PathVariable UUID id, RedirectAttributes flash) {
        CheckResult result = offerService.reviewOffer(offers.findById(id));
        if (result.allowed()) flash.addFlashAttribute("notice", "Предложение опубликовано.");
        else flash.addFlashAttribute("error", "Предложение отклонено. " + result.reason());
        return "redirect:/admin";
    }

    @GetMapping("/admin/cases")
    public String showSupportCases(Model model) {
        model.addAttribute("cases", cases.findAll());
        return "admin-cases";
    }

    @PostMapping("/admin/cases/{id}/review")
    public String reviewCase(@PathVariable UUID id) {
        cases.reviewCase(cases.find(id));
        return "redirect:/admin/cases";
    }
}
