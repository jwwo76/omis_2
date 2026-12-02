package omis.web;

import omis.domain.ScenarioException;
import omis.domain.Dispute;
import omis.service.SupportService;
import omis.service.OfferService;
import omis.service.DisputeService;
import omis.storage.OfferRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
public class AdministratorInterfaceWithDisputes extends AdministratorInterface {
    private final DisputeService disputes;

    public AdministratorInterfaceWithDisputes(SupportService cases, OfferRepository offers,
                                            OfferService service, DisputeService disputes) {
        super(cases, offers, service);
        this.disputes = disputes;
    }

    @Override
    @GetMapping("/admin/cases")
    public String showSupportCases(Model model) {
        return super.showSupportCases(model);
    }

    @PostMapping("/admin/cases/{id}/decision")
    public String reviewDispute(@PathVariable UUID id, @RequestParam String decision) {
        if (!(cases.find(id) instanceof Dispute dispute)) throw new ScenarioException("Спор не найден.");
        disputes.resolve(dispute, decision);
        return "redirect:/admin/cases";
    }
}
