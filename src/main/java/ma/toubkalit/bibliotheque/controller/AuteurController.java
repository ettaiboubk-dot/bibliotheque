package ma.toubkalit.bibliotheque.controller;

import jakarta.validation.Valid;
import ma.toubkalit.bibliotheque.model.Auteur;
import ma.toubkalit.bibliotheque.service.AuteurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auteurs")
public class AuteurController {

    private final AuteurService auteurService;

    public AuteurController(AuteurService auteurService) {
        this.auteurService = auteurService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("auteurs", auteurService.findAll());
        return "auteurs/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("auteur", new Auteur());
        return "auteurs/form";
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("auteur", auteurService.findById(id));
        return "auteurs/form";
    }

    @PostMapping("/enregistrer")
    public String save(@Valid @ModelAttribute("auteur") Auteur auteur,
                       BindingResult br,
                       RedirectAttributes ra) {
        if (br.hasErrors()) return "auteurs/form";
        boolean creation = (auteur.getId() == null);
        auteurService.save(auteur);
        ra.addFlashAttribute("success", creation ? "Auteur ajouté." : "Auteur modifié.");
        return "redirect:/auteurs";
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            auteurService.delete(id);
            ra.addFlashAttribute("success", "Auteur supprimé.");
        } catch (IllegalStateException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/auteurs";
    }
}
