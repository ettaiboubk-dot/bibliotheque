package ma.toubkalit.bibliotheque.controller;

import ma.toubkalit.bibliotheque.service.StatistiqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/statistiques")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    public StatistiqueController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping
    public String stats(Model model) {
        java.util.Map<String, Long> mois = statistiqueService.empruntsParMois();
        java.util.Map<String, Long> auteurs = statistiqueService.topAuteurs(5);
        model.addAttribute("empruntsParMois", mois);
        model.addAttribute("topAuteurs", auteurs);
        model.addAttribute("maxMois",
                mois.values().stream().mapToLong(Long::longValue).max().orElse(1));
        model.addAttribute("maxAuteurs",
                auteurs.values().stream().mapToLong(Long::longValue).max().orElse(1));
        model.addAttribute("tauxRetard", statistiqueService.tauxRetard());
        model.addAttribute("totalEmprunts", statistiqueService.totalEmprunts());
        model.addAttribute("enCours", statistiqueService.enCours());
        model.addAttribute("enRetard", statistiqueService.enRetard());
        model.addAttribute("retournes", statistiqueService.retournes());
        return "statistiques";
    }
}
