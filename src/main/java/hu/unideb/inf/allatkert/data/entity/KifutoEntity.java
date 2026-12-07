package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "KIFUTO")
public class KifutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nev;

    /** Állatkerti zóna, pl. "Afrika", "Ázsia" */
    @Column(nullable = false, length = 50)
    private String zona;

    @Column(nullable = false)
    private Integer kapacitas;

    /** Pl. trópusi, mérsékelt, sarkvidéki */
    @Column(length = 30)
    private String eghajlat;

    /** Gondozói beosztás: mely gondozók felelnek ezért a kifutóért. */
    @ManyToMany
    @JoinTable(name = "GONDOZO_BEOSZTAS",
            joinColumns = @JoinColumn(name = "kifuto_id"),
            inverseJoinColumns = @JoinColumn(name = "felh_id"))
    private Set<FelhasznaloEntity> gondozok = new HashSet<>();

    public KifutoEntity() {
    }

    public KifutoEntity(String nev, String zona, Integer kapacitas, String eghajlat) {
        this.nev = nev;
        this.zona = zona;
        this.kapacitas = kapacitas;
        this.eghajlat = eghajlat;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public Integer getKapacitas() { return kapacitas; }
    public void setKapacitas(Integer kapacitas) { this.kapacitas = kapacitas; }
    public String getEghajlat() { return eghajlat; }
    public void setEghajlat(String eghajlat) { this.eghajlat = eghajlat; }
    public Set<FelhasznaloEntity> getGondozok() { return gondozok; }
    public void setGondozok(Set<FelhasznaloEntity> gondozok) { this.gondozok = gondozok; }
}
