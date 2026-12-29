package edu.fje.daw2.exercicis.ex07login;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Entity
public class Usuari {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    // Mai la contrasenya en clar: només el hash BCrypt
    @Column(nullable = false)
    private String hashContrasenya;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    protected Usuari() {
    }

    public Usuari(String nom, String hashContrasenya, Rol rol) {
        this.nom = nom;
        this.hashContrasenya = hashContrasenya;
        this.rol = rol;
    }

    public String getNom() {
        return nom;
    }

    public String getHashContrasenya() {
        return hashContrasenya;
    }

    public Rol getRol() {
        return rol;
    }
}
