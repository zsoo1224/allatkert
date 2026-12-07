package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;

/**
 * Jogosultság (szerepkör): ADMIN, ALLATORVOS, GONDOZO.
 */
@Entity
@Table(name = "JOGOSULTSAG")
public class JogEntity implements GrantedAuthority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 30, nullable = false, unique = true)
    private String nev;

    @Column
    private String leiras;

    public JogEntity() {
    }

    public JogEntity(String nev, String leiras) {
        this.nev = nev;
        this.leiras = leiras;
    }

    @Override
    public String getAuthority() {
        return nev;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getLeiras() { return leiras; }
    public void setLeiras(String leiras) { this.leiras = leiras; }
}
