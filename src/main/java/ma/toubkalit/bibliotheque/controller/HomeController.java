package ma.toubkalit.bibliotheque.controller;

import ma.toubkalit.bibliotheque.service.AuteurService;
import ma.toubkalit.bibliotheque.service.EmpruntService;
import ma.toubkalit.bibliotheque.service.LivreService;
import ma.toubkalit.bibliotheque.service.StatistiqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final LivreService livreService;
    private final AuteurService auteurService;
    private final EmpruntService empruntService;
    private final StatistiqueService statistiqueService;

    public HomeController(LivreService livreService, AuteurService auteurService,
                          EmpruntService empruntService, StatistiqueService statistiqueService) {
        this.livreService = livreService;
        this.auteurService = auteurService;
        this.empruntService = empruntService;
        this.statistiqueService = statistiqueService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("nbLivres", livreService.countTotal());
        model.addAttribute("nbDisponibles", livreService.countDisponibles());
        model.addAttribute("nbIndisponibles", livreService.countIndisponibles());
        model.addAttribute("nbAuteurs", auteurService.findAll().size());
        model.addAttribute("nbEmprunts", statistiqueService.totalEmprunts());
        model.addAttribute("nbEnCours", statistiqueService.enCours());
        model.addAttribute("nbEnRetard", statistiqueService.enRetard());
        return "home";
    }
}
