package ma.toubkalit.bibliotheque.controller;

import jakarta.validation.Valid;
import ma.toubkalit.bibliotheque.model.Emprunt;
import ma.toubkalit.bibliotheque.model.StatutEmprunt;
import ma.toubkalit.bibliotheque.service.EmpruntService;
import ma.toubkalit.bibliotheque.service.LivreService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    private final EmpruntService empruntService;
    private final LivreService livreService;

    public EmpruntController(EmpruntService empruntService, LivreService livreService) {
        this.empruntService = empruntService;
        this.livreService = livreService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) StatutEmprunt statut,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                       Model model) {
        model.addAttribute("emprunts", empruntService.rechercher(statut, debut, fin));
        model.addAttribute("statuts", StatutEmprunt.values());
        model.addAttribute("fStatut", statut);
        model.addAttribute("fDebut", debut);
        model.addAttribute("fFin", fin);
        return "emprunts/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        Emprunt e = new Emprunt();
        e.setDateEmprunt(LocalDate.now());
        e.setDateRetourPrevue(LocalDate.now().plusDays(14));
        model.addAttribute("emprunt", e);
        // seuls les livres disponibles peuvent être empruntés
        model.addAttribute("livresDisponibles",
                livreService.rechercher(null, null, true, null));
        return "emprunts/form";
    }

    @PostMapping("/enregistrer")
    public String save(@Valid @ModelAttribute("emprunt") Emprunt emprunt,
                       BindingResult br,
                       Model model,
                       RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("livresDisponibles",
                    livreService.rechercher(null, null, true, null));
            return "emprunts/form";
        }
        try {
            empruntService.creer(emprunt);
            ra.addFlashAttribute("success", "Emprunt enregistré.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/emprunts/nouveau";
        }
        return "redirect:/emprunts";
    }

    @PostMapping("/{id}/retourner")
    public String retourner(@PathVariable Long id, RedirectAttributes ra) {
        empruntService.retourner(id);
        ra.addFlashAttribute("success", "Retour enregistré.");
        return "redirect:/emprunts";
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        empruntService.delete(id);
        ra.addFlashAttribute("success", "Emprunt supprimé.");
        return "redirect:/emprunts";
    }
}
