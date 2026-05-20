package ma.toubkalit.bibliotheque.controller;

import jakarta.validation.Valid;
import ma.toubkalit.bibliotheque.model.Categorie;
import ma.toubkalit.bibliotheque.model.Livre;
import ma.toubkalit.bibliotheque.service.AuteurService;
import ma.toubkalit.bibliotheque.service.LivreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livres")
public class LivreController {

    private final LivreService livreService;
    private final AuteurService auteurService;

    public LivreController(LivreService livreService, AuteurService auteurService) {
        this.livreService = livreService;
        this.auteurService = auteurService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Categorie categorie,
                       @RequestParam(required = false) Long auteurId,
                       @RequestParam(required = false) Boolean disponible,
                       @RequestParam(required = false) String q,
                       Model model) {
        model.addAttribute("livres", livreService.rechercher(categorie, auteurId, disponible, q));
        model.addAttribute("categories", Categorie.values());
        model.addAttribute("auteurs", auteurService.findAll());
        // re-injection pour conserver les filtres dans le formulaire
        model.addAttribute("fCategorie", categorie);
        model.addAttribute("fAuteurId", auteurId);
        model.addAttribute("fDisponible", disponible);
        model.addAttribute("fQ", q);
        return "livres/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("livre", new Livre());
        model.addAttribute("categories", Categorie.values());
        model.addAttribute("auteurs", auteurService.findAll());
        return "livres/form";
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("livre", livreService.findById(id));
        model.addAttribute("categories", Categorie.values());
        model.addAttribute("auteurs", auteurService.findAll());
        return "livres/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("livre", livreService.findById(id));
        return "livres/detail";
    }

    @PostMapping("/enregistrer")
    public String save(@Valid @ModelAttribute("livre") Livre livre,
                       BindingResult br,
                       Model model,
                       RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("categories", Categorie.values());
            model.addAttribute("auteurs", auteurService.findAll());
            return "livres/form";
        }
        boolean creation = (livre.getId() == null);
        livreService.save(livre);
        ra.addFlashAttribute("success", creation ? "Livre ajouté." : "Livre modifié.");
        return "redirect:/livres";
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        livreService.delete(id);
        ra.addFlashAttribute("success", "Livre supprimé.");
        return "redirect:/livres";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Livre l = livreService.toggleDisponibilite(id);
        ra.addFlashAttribute("success",
                "Livre marqué comme " + (l.isDisponible() ? "disponible." : "indisponible."));
        return "redirect:/livres";
    }
}
