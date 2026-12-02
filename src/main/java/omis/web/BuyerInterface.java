package omis.web;

import omis.domain.Statuses.OrderStatus;
import omis.domain.*;
import omis.service.*;
import omis.storage.Data;
import omis.storage.OrderRepository;
import omis.storage.RequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class BuyerInterface {
    protected final AccountService accounts;
    protected final OrderRepository orders;
    protected final Clock clock;

    private final OfferCatalog catalog;
    private final PurchaseService purchases;
    private final RequestController requests;
    private final RequestRepository history;
    private final Data.Models models;
    private final SupportService cases;

    public BuyerInterface(AccountService accounts, OrderRepository orders, Clock clock,
                                OfferCatalog catalog, PurchaseService purchases, RequestController requests,
                                RequestRepository history, Data.Models models, SupportService cases) {
        this.accounts = accounts;
        this.orders = orders;
        this.clock = clock;
        this.catalog = catalog;
        this.purchases = purchases;
        this.requests = requests;
        this.history = history;
        this.models = models;
        this.cases = cases;
    }

    @GetMapping("/catalog")
    public String showCatalog(Principal principal, Model model,
                                  @RequestParam(defaultValue = "") String q,
                                  @RequestParam(required = false) UUID modelId,
                                  @RequestParam(required = false) BigDecimal maxPrice,
                                  @RequestParam(required = false) Integer minUnits,
                                  @RequestParam(required = false) Integer minDays) {
        String query = q.strip().toLowerCase(Locale.ROOT);
        List<Offer> offers = catalog.getOffers(accounts.find(principal.getName())).stream()
                .filter(p -> matchesSearch(p.getModel(), query))
                .filter(p -> modelId == null || p.getModel().getId().equals(modelId))
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .filter(p -> minUnits == null || p.getSaleUnits() >= minUnits)
                .filter(p -> minDays == null || p.getDurationDays() >= minDays)
                .toList();
        model.addAttribute("offers", offers);
        model.addAttribute("models", models.list());
        model.addAttribute("q", q);
        model.addAttribute("modelId", modelId);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("minUnits", minUnits);
        model.addAttribute("minDays", minDays);
        return "catalog";
    }

    @GetMapping("/catalog/{id}")
    public String showOffer(@PathVariable UUID id, Model model) {
        model.addAttribute("offer", catalog.findAvailable(id));
        return "offer";
    }

    @PostMapping("/catalog/{id}/buy")
    public String buyAccess(@PathVariable UUID id, Principal principal) {
        AccessOrder order = purchases.buyAccess(accounts.find(principal.getName()), catalog.findAvailable(id));
        return "redirect:/orders/" + order.getId() + "/checkout";
    }

    @GetMapping("/orders")
    public String showAccessOrders(Principal principal, Model model) {
        model.addAttribute("orders", orders.findByBuyer(accounts.find(principal.getName())));
        model.addAttribute("now", clock.instant());
        return "orders";
    }

    @GetMapping("/orders/{id}/checkout")
    public String showCheckout(@PathVariable UUID id, Principal principal, Model model) {
        AccessOrder order = findOwnedOrder(id, principal);
        if (order.getStatus() != OrderStatus.AWAITING_PAYMENT) return "redirect:/orders/" + id;
        model.addAttribute("order", order);
        return "checkout";
    }

    @PostMapping("/orders/{id}/pay")
    public String pay(@PathVariable UUID id, @RequestParam(defaultValue = "true") boolean success,
                           Principal principal, RedirectAttributes flash) {
        CheckResult result = purchases.confirmPayment(findOwnedOrder(id, principal), success);
        if (!result.allowed()) {
            showError(result.reason(), flash);
            return "redirect:/orders/" + id + "/checkout";
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelPurchase(@PathVariable UUID id, Principal principal) {
        AccessOrder order = findOwnedOrder(id, principal);
        purchases.cancelPurchase(order);
        return "redirect:/catalog/" + order.getOffer().getId();
    }

    @GetMapping("/orders/{id}")
    public String showOrder(@PathVariable UUID id, Principal principal, Model model) {
        AccessOrder order = findOwnedOrder(id, principal);
        if (order.getStatus() == OrderStatus.AWAITING_PAYMENT) return "redirect:/orders/" + id + "/checkout";
        return showOrder(order, model);
    }

    protected String showOrder(AccessOrder order, Model model) {
        Instant now = clock.instant();
        model.addAttribute("order", order);
        model.addAttribute("history", history.history(order));
        model.addAttribute("access", order.checkAccess(now));
        model.addAttribute("now", now);
        model.addAttribute("complete", order.isCompleted(now));
        return "workspace";
    }

    @PostMapping("/orders/{id}/requests")
    public String submitRequest(@PathVariable UUID id, @RequestParam String text,
                                  Principal principal, RedirectAttributes flash) {
        findOwnedOrder(id, principal);
        ModelResponse response = requests.processRequest(id, text);
        if (response.denialReason() == null) showAnswer(response.answer(), response.remainingUnits(), flash);
        else {
            showError(response.denialReason(), flash);
            flash.addFlashAttribute("draft", text.length() <= 4000 ? text : "");
        }
        return "redirect:/orders/" + id;
    }

    public void showAnswer(String answer, int remainingUnits, RedirectAttributes flash) {
        // The workspace reads the reply from history and uses this balance for its live announcement.
        flash.addFlashAttribute("answered", answer);
        flash.addFlashAttribute("answerRemainder", remainingUnits);
    }

    public void showError(String reason, RedirectAttributes flash) {
        flash.addFlashAttribute("error", reason);
    }

    @GetMapping("/support")
    public String showSupportCases(Principal principal, Model model) {
        UserAccount user = accounts.find(principal.getName());
        model.addAttribute("cases", cases.findForAuthor(user));
        model.addAttribute("orders", orders.findRelatedTo(user));
        return "support";
    }

    @PostMapping("/support")
    public String createCase(@RequestParam String subject, @RequestParam String text,
                                  @RequestParam(required = false) UUID orderId, Principal principal) {
        UserAccount user = accounts.find(principal.getName());
        cases.createCase(user, orderId == null ? null : orders.findById(orderId), subject, text);
        return "redirect:/support";
    }

    protected AccessOrder findOwnedOrder(UUID id, Principal principal) {
        AccessOrder order = orders.findById(id);
        if (!order.getBuyer().getEmail().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return order;
    }

    private boolean matchesSearch(AiModel model, String query) {
        String searchFields = String.join(" ", model.getName(), model.getTask(), model.getProvider().getLabel());
        return searchFields.toLowerCase(Locale.ROOT).contains(query);
    }
}
