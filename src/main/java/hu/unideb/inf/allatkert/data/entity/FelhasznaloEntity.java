package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "FELHASZNALO")
public class FelhasznaloEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "felhnev", length = 50, nullable = false, unique = true)
    private String felhasznalonev;

    @Column(nullable = false)
    private String jelszo;

    @Column(nullable = false, length = 100)
    private String nev;

    @Column(length = 100, nullable = false, unique = true)
    private String email;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "FELHASZNALO_JOG",
            joinColumns = @JoinColumn(name = "felh_id"),
            inverseJoinColumns = @JoinColumn(name = "jog_id"))
    private Set<JogEntity> jogosultsagok = new HashSet<>();

    public FelhasznaloEntity() {
    }

    public boolean vanJoga(String jogNev) {
        return jogosultsagok.stream().anyMatch(j -> j.getNev().equals(jogNev));
    }

    public List<String> jogNevek() {
        return jogosultsagok.stream().map(JogEntity::getNev).sorted().toList();
    }

    // --- UserDetails ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return jogosultsagok;
    }

    @Override
    public String getPassword() {
        return jelszo;
    }

    @Override
    public String getUsername() {
        return felhasznalonev;
    }

    // --- getterek / setterek ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFelhasznalonev() { return felhasznalonev; }
    public void setFelhasznalonev(String felhasznalonev) { this.felhasznalonev = felhasznalonev; }
    public String getJelszo() { return jelszo; }
    public void setJelszo(String jelszo) { this.jelszo = jelszo; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Set<JogEntity> getJogosultsagok() { return jogosultsagok; }
    public void setJogosultsagok(Set<JogEntity> jogosultsagok) { this.jogosultsagok = jogosultsagok; }
}
