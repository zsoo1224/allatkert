package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ETETES")
public class EtetesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "allat_id")
    private AllatEntity allat;

    /** Ki etetett */
    @ManyToOne(optional = false)
    @JoinColumn(name = "gondozo_id")
    private FelhasznaloEntity gondozo;

    @Column(nullable = false, length = 100)
    private String takarmany;

    @Column(name = "mennyiseg_kg", nullable = false)
    private Double mennyisegKg;

    @Column(nullable = false)
    private LocalDateTime idopont;

    @Column(length = 500)
    private String megjegyzes;

    public EtetesEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AllatEntity getAllat() { return allat; }
    public void setAllat(AllatEntity allat) { this.allat = allat; }
    public FelhasznaloEntity getGondozo() { return gondozo; }
    public void setGondozo(FelhasznaloEntity gondozo) { this.gondozo = gondozo; }
    public String getTakarmany() { return takarmany; }
    public void setTakarmany(String takarmany) { this.takarmany = takarmany; }
    public Double getMennyisegKg() { return mennyisegKg; }
    public void setMennyisegKg(Double mennyisegKg) { this.mennyisegKg = mennyisegKg; }
    public LocalDateTime getIdopont() { return idopont; }
    public void setIdopont(LocalDateTime idopont) { this.idopont = idopont; }
    public String getMegjegyzes() { return megjegyzes; }
    public void setMegjegyzes(String megjegyzes) { this.megjegyzes = megjegyzes; }
}
