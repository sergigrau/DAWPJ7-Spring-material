package edu.fje.daw2.exercicis.ex13fitxers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * Exercici 13: valida el fitxer, desa la fitxa a MySQL i el contingut al disc.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class FitxerService {

    static final long MIDA_MAXIMA = 2 * 1024 * 1024;

    private final FitxerRepository fitxers;
    private final Path directori;

    public FitxerService(FitxerRepository fitxers, @Value("${app.fitxers.directori}") Path directori) {
        this.fitxers = fitxers;
        this.directori = directori.toAbsolutePath();
    }

    public List<Fitxer> tots() {
        return fitxers.findAll();
    }

    public Fitxer un(UUID id) {
        return fitxers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public Fitxer desar(MultipartFile pujat) {
        if (pujat.isEmpty()) {
            throw new FitxerNoValidException("Tria un fitxer");
        }
        if (pujat.getSize() > MIDA_MAXIMA) {
            throw new FitxerNoValidException("El fitxer no pot superar els 2 MB");
        }
        try {
            byte[] contingut = pujat.getBytes();
            TipusFitxer tipus = TipusFitxer.detectar(contingut)
                    .orElseThrow(() -> new FitxerNoValidException("Només s'accepten fitxers PDF, PNG i JPEG"));
            Fitxer fitxer = fitxers.saveAndFlush(new Fitxer(nomSegur(pujat), tipus, contingut.length));
            Files.createDirectories(directori);
            // Al disc mai no es fa servir el nom original: "../../etc/passwd" també és un nom
            Files.write(cami(fitxer.getId()), contingut);
            return fitxer;
        } catch (IOException e) {
            // En ser una RuntimeException, la transacció desfà la fitxa de MySQL
            throw new UncheckedIOException(e);
        }
    }

    public Resource contingut(Fitxer fitxer) {
        Resource recurs = new FileSystemResource(cami(fitxer.getId()));
        if (!recurs.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return recurs;
    }

    @Transactional
    public void esborrar(UUID id) {
        fitxers.delete(un(id));
        fitxers.flush();
        try {
            Files.deleteIfExists(cami(id));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path cami(UUID id) {
        return directori.resolve(id.toString());
    }

    private static String nomSegur(MultipartFile pujat) {
        String nom = pujat.getOriginalFilename();
        if (nom == null || nom.isBlank()) {
            return "fitxer";
        }
        nom = nom.substring(Math.max(nom.lastIndexOf('/'), nom.lastIndexOf('\\')) + 1);
        return nom.length() > 200 ? nom.substring(nom.length() - 200) : nom;
    }
}
