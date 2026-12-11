package co.escampa.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Una cuenta de Escampa. La contraseña se guarda solo como hash de BCrypt.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "clave_hash", nullable = false, length = 72)
    private String claveHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Usuario() {
    }

    public Usuario(String nombre, String email, String claveHash) {
        this.nombre = nombre;
        this.email = email;
        this.claveHash = claveHash;
    }

    @PrePersist
    void alCrear() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
