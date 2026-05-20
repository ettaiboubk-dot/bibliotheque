package ma.toubkalit.bibliotheque.config;

import ma.toubkalit.bibliotheque.model.Auteur;
import ma.toubkalit.bibliotheque.model.Livre;
import ma.toubkalit.bibliotheque.repository.AuteurRepository;
import ma.toubkalit.bibliotheque.repository.LivreRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuteurRepository auteurRepository;
    private final LivreRepository livreRepository;

    public WebConfig(AuteurRepository auteurRepository, LivreRepository livreRepository) {
        this.auteurRepository = auteurRepository;
        this.livreRepository = livreRepository;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new Converter<String, Auteur>() {
            @Override
            public Auteur convert(String source) {
                if (source == null || source.isBlank()) return null;
                return auteurRepository.findById(Long.valueOf(source)).orElse(null);
            }
        });
        registry.addConverter(new Converter<String, Livre>() {
            @Override
            public Livre convert(String source) {
                if (source == null || source.isBlank()) return null;
                return livreRepository.findById(Long.valueOf(source)).orElse(null);
            }
        });
    }
}
