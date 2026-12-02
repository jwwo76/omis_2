package omis.web;

import omis.DemoData;
import omis.domain.ScenarioException;
import omis.domain.Role;
import omis.service.AccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class AccountInterface {
    private final AccountService accounts;
    private final boolean demo;
    private final boolean demoAdmin;

    public AccountInterface(AccountService accounts, @Value("${omis.demo}") boolean demo,
                                 @Value("${omis.admin.password}") String adminPassword) {
        this.accounts = accounts;
        this.demo = demo;
        this.demoAdmin = demo && adminPassword.isBlank();
    }

    @GetMapping("/")
    public String home(Principal principal) {
        return accounts.find(principal.getName()).getRole() == Role.ADMINISTRATOR ? "redirect:/admin" : "redirect:/catalog";
    }

    @GetMapping("/login")
    public String showLogin(Principal principal, Model model) {
        if (principal != null) return "redirect:/";
        model.addAttribute("demo", demo);
        model.addAttribute("demoAdmin", demoAdmin);
        model.addAttribute("demoPassword", DemoData.DEMO_PASSWORD);
        return "login";
    }

    @GetMapping("/register")
    public String showRegistration() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name, @RequestParam String email,
                                      @RequestParam String password, Model model, RedirectAttributes flash) {
        try {
            accounts.register(name, email, password);
        } catch (ScenarioException failure) {
            model.addAttribute("error", failure.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("email", email);
            return "register";
        }
        flash.addFlashAttribute("notice", "Учётная запись создана. Войдите в систему.");
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String showProfile(Principal principal, Model model) {
        var user = accounts.find(principal.getName());
        model.addAttribute("account", user);
        model.addAttribute("admin", user.getRole() == Role.ADMINISTRATOR);
        return "profile";
    }

    @PostMapping("/profile/preferences")
    public String setPersonalized(@RequestParam(defaultValue = "false") boolean personalized, Principal principal,
                                   RedirectAttributes flash) {
        accounts.setPersonalized(principal.getName(), personalized);
        flash.addFlashAttribute("notice", "Настройки сохранены.");
        return "redirect:/profile";
    }
}
