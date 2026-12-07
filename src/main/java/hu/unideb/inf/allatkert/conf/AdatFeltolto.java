package hu.unideb.inf.allatkert.conf;

import hu.unideb.inf.allatkert.data.entity.*;
import hu.unideb.inf.allatkert.data.repository.*;
import hu.unideb.inf.allatkert.service.Jogok;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Indításkor tesztadatokkal tölti fel a (memóriában lévő H2) adatbázist.
 * A dátumok a mai naphoz képest relatívak, így az áttekintő oldal mindig "élő" adatokat mutat.
 *
 * Bejelentkezési adatok:
 *   admin   / admin123    (ADMIN)
 *   drvarga / orvos123    (ALLATORVOS)
 *   bence   / gondozo123  (GONDOZO – afrikai kifutók)
 *   eszter  / gondozo123  (GONDOZO – ázsiai kifutók)
 *   lili    / gondozo123  (GONDOZO – pingvinek, makik, szavanna)
 */
@Component
public class AdatFeltolto implements CommandLineRunner {

    private final JogRepository jogRepo;
    private final FelhasznaloRepository felhRepo;
    private final FajRepository fajRepo;
    private final KifutoRepository kifutoRepo;
    private final CimkeRepository cimkeRepo;
    private final AllatRepository allatRepo;
    private final EtetesRepository etetesRepo;
    private final EgeszsegugyiBejegyzesRepository bejegyzesRepo;
    private final PasswordEncoder passwordEncoder;

    public AdatFeltolto(JogRepository jogRepo, FelhasznaloRepository felhRepo, FajRepository fajRepo,
                        KifutoRepository kifutoRepo, CimkeRepository cimkeRepo, AllatRepository allatRepo,
                        EtetesRepository etetesRepo, EgeszsegugyiBejegyzesRepository bejegyzesRepo,
                        PasswordEncoder passwordEncoder) {
        this.jogRepo = jogRepo;
        this.felhRepo = felhRepo;
        this.fajRepo = fajRepo;
        this.kifutoRepo = kifutoRepo;
        this.cimkeRepo = cimkeRepo;
        this.allatRepo = allatRepo;
        this.etetesRepo = etetesRepo;
        this.bejegyzesRepo = bejegyzesRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (felhRepo.count() > 0) {
            return;
        }

        // --- Jogosultságok ---
        JogEntity admin = jogRepo.save(new JogEntity(Jogok.ADMIN, "Teljes hozzáférés, felhasználókezelés"));
        JogEntity orvos = jogRepo.save(new JogEntity(Jogok.ALLATORVOS, "Egészségügyi bejegyzések rögzítése"));
        JogEntity gondozo = jogRepo.save(new JogEntity(Jogok.GONDOZO, "Etetések rögzítése a saját kifutókban"));

        // --- Felhasználók ---
        FelhasznaloEntity uAdmin = felhasznalo("admin", "admin123", "Kiss Anna", "admin@allatkert.hu", admin);
        FelhasznaloEntity uOrvos = felhasznalo("drvarga", "orvos123", "Dr. Varga Péter", "varga.peter@allatkert.hu", orvos);
        FelhasznaloEntity uBence = felhasznalo("bence", "gondozo123", "Nagy Bence", "nagy.bence@allatkert.hu", gondozo);
        FelhasznaloEntity uEszter = felhasznalo("eszter", "gondozo123", "Tóth Eszter", "toth.eszter@allatkert.hu", gondozo);
        FelhasznaloEntity uLili = felhasznalo("lili", "gondozo123", "Horváth Lili", "horvath.lili@allatkert.hu", gondozo);

        // --- Fajok ---
        FajEntity oroszlan = fajRepo.save(new FajEntity("Afrikai oroszlán", "Panthera leo", "Sebezhető", "ragadozó",
                "Az egyetlen társas életet élő macskaféle. A falkát rokon nőstények és 1-2 hím alkotja."));
        FajEntity zsiraf = fajRepo.save(new FajEntity("Recés zsiráf", "Giraffa reticulata", "Veszélyeztetett", "növényevő",
                "A világ legmagasabb szárazföldi állata, akár 5,5 méteresre is megnő."));
        FajEntity zebra = fajRepo.save(new FajEntity("Alföldi zebra", "Equus quagga", "Mérsékelten fenyegetett", "növényevő",
                "Csíkozata egyedi, mint az ujjlenyomat. Csordában él."));
        FajEntity elefant = fajRepo.save(new FajEntity("Afrikai elefánt", "Loxodonta africana", "Veszélyeztetett", "növényevő",
                "A legnagyobb szárazföldi emlős. Naponta akár 150 kg táplálékot is elfogyaszt."));
        FajEntity tigris = fajRepo.save(new FajEntity("Szumátrai tigris", "Panthera tigris sumatrae", "Súlyosan veszélyeztetett", "ragadozó",
                "A legkisebb tigris-alfaj; a vadonban kevesebb mint 600 példány él."));
        FajEntity panda = fajRepo.save(new FajEntity("Vörös panda", "Ailurus fulgens", "Veszélyeztetett", "növényevő",
                "Táplálékának nagy része bambusz. Idejének nagy részét fákon tölti."));
        FajEntity hoparduc = fajRepo.save(new FajEntity("Hópárduc", "Panthera uncia", "Sebezhető", "ragadozó",
                "Közép-Ázsia magashegységeinek rejtőzködő ragadozója."));
        FajEntity pingvin = fajRepo.save(new FajEntity("Humboldt-pingvin", "Spheniscus humboldti", "Sebezhető", "halevő",
                "Peru és Chile partvidékén él; kiválóan úszik, akár 30 km/h sebességgel."));
        FajEntity maki = fajRepo.save(new FajEntity("Gyűrűsfarkú maki", "Lemur catta", "Veszélyeztetett", "mindenevő",
                "Madagaszkár endemikus faja. Csíkos farkát kommunikációra használja."));

        // --- Kifutók + gondozói beosztás ---
        KifutoEntity szavanna = kifuto("Szavanna", "Afrika", 12, "száraz", uBence, uLili);
        KifutoEntity sziklak = kifuto("Oroszlánsziklák", "Afrika", 6, "száraz", uBence);
        KifutoEntity elefanthaz = kifuto("Elefántház", "Afrika", 5, "trópusi", uBence);
        KifutoEntity tigrisvolgy = kifuto("Tigrisvölgy", "Ázsia", 4, "trópusi", uEszter);
        KifutoEntity bambuszerdo = kifuto("Bambuszerdő", "Ázsia", 5, "mérsékelt", uEszter);
        KifutoEntity hegyi = kifuto("Hegyi kifutó", "Ázsia", 3, "hideg", uEszter);
        KifutoEntity pingvinpart = kifuto("Pingvinpart", "Dél-Amerika", 20, "hideg", uLili);
        KifutoEntity madagaszkar = kifuto("Madagaszkár-sziget", "Madagaszkár", 10, "trópusi", uLili);

        // --- Címkék ---
        CimkeEntity veszelyes = cimkeRepo.save(new CimkeEntity("Veszélyes", "#c0392b"));
        CimkeEntity tenyesz = cimkeRepo.save(new CimkeEntity("Tenyészprogram", "#2e7d32"));
        CimkeEntity uj = cimkeRepo.save(new CimkeEntity("Új érkező", "#1565c0"));
        CimkeEntity idos = cimkeRepo.save(new CimkeEntity("Idős", "#8d6e63"));
        CimkeEntity etrend = cimkeRepo.save(new CimkeEntity("Különleges étrend", "#ef6c00"));
        CimkeEntity kedvenc = cimkeRepo.save(new CimkeEntity("Látogatói kedvenc", "#8e24aa"));

        LocalDate ma = LocalDate.now();

        // --- Állatok ---
        AllatEntity simba = allat("Simba", "hím", ma.minusYears(9), ma.minusYears(6), oroszlan, sziklak,
                "A falka vezérhímje.", veszelyes, kedvenc);
        AllatEntity nala = allat("Nala", "nőstény", ma.minusYears(8), ma.minusYears(6), oroszlan, sziklak,
                null, veszelyes, tenyesz);
        AllatEntity kiara = allat("Kiara", "nőstény", ma.minusYears(2), ma.minusDays(40), oroszlan, sziklak,
                "Szegedről érkezett, még szoktatási időszakban van.", veszelyes, uj);
        AllatEntity zsofi = allat("Zsófi", "nőstény", ma.minusYears(7), ma.minusYears(5), zsiraf, szavanna,
                null, kedvenc);
        AllatEntity goliat = allat("Góliát", "hím", ma.minusYears(11), ma.minusYears(9), zsiraf, szavanna,
                null, tenyesz);
        AllatEntity csikos = allat("Csíkos", "hím", ma.minusYears(6), ma.minusYears(4), zebra, szavanna, null);
        AllatEntity panni = allat("Panni", "nőstény", ma.minusYears(3), ma.minusDays(25), zebra, szavanna,
                null, uj);
        AllatEntity tobias = allat("Tóbiás", "hím", ma.minusYears(42), ma.minusYears(30), elefant, elefanthaz,
                "Ízületi problémák miatt puhább talajú részen tartjuk.", veszelyes, idos, etrend);
        AllatEntity malaika = allat("Malaika", "nőstény", ma.minusYears(19), ma.minusYears(12), elefant, elefanthaz,
                null, tenyesz);
        AllatEntity raja = allat("Raja", "hím", ma.minusYears(8), ma.minusYears(5), tigris, tigrisvolgy,
                null, veszelyes, tenyesz);
        AllatEntity szuri = allat("Szuri", "nőstény", ma.minusYears(6), ma.minusYears(3), tigris, tigrisvolgy,
                null, veszelyes);
        AllatEntity pipacs = allat("Pipacs", "nőstény", ma.minusYears(5), ma.minusYears(4), panda, bambuszerdo,
                "Csak friss bambuszt fogad el.", kedvenc, etrend);
        AllatEntity moha = allat("Moha", "hím", ma.minusYears(2), ma.minusDays(60), panda, bambuszerdo,
                null, uj);
        AllatEntity irbisz = allat("Irbisz", "hím", ma.minusYears(10), ma.minusYears(7), hoparduc, hegyi,
                null, veszelyes, idos);
        AllatEntity frakk = allat("Frakk", "hím", ma.minusYears(4), ma.minusYears(4), pingvin, pingvinpart, null, kedvenc);
        AllatEntity potty = allat("Pötty", "nőstény", ma.minusYears(3), ma.minusYears(3), pingvin, pingvinpart, null, tenyesz);
        AllatEntity hullam = allat("Hullám", "nőstény", ma.minusYears(1), ma.minusYears(1), pingvin, pingvinpart, null);
        AllatEntity csipet = allat("Csipet", "nőstény", ma.minusYears(6), ma.minusYears(5), maki, madagaszkar, null, kedvenc);
        AllatEntity lolo = allat("Lolo", "hím", ma.minusYears(4), ma.minusYears(3), maki, madagaszkar, null);
        AllatEntity mazsola = allat("Mazsola", "nőstény", ma.minusYears(1), ma.minusDays(10), maki, madagaszkar, null, uj);

        // --- Etetések (ma és tegnap) ---
        LocalDateTime maReggel = ma.atTime(8, 0);
        etetes(simba, uBence, "Marhahús", 7.5, maReggel.plusMinutes(10), null);
        etetes(nala, uBence, "Marhahús", 5.0, maReggel.plusMinutes(15), null);
        etetes(kiara, uBence, "Csirkehús", 3.5, maReggel.plusMinutes(20), "Jó étvággyal evett.");
        etetes(tobias, uBence, "Széna és puha gyümölcs", 60.0, maReggel.plusMinutes(45), "Különleges étrend szerint.");
        etetes(malaika, uBence, "Széna, ág és répa", 80.0, maReggel.plusMinutes(50), null);
        etetes(raja, uEszter, "Marhahús", 6.0, maReggel.plusHours(1), null);
        etetes(pipacs, uEszter, "Friss bambusz", 2.0, maReggel.plusHours(1).plusMinutes(20), null);
        etetes(frakk, uLili, "Hering", 0.8, maReggel.plusHours(2), null);
        etetes(potty, uLili, "Hering", 0.7, maReggel.plusHours(2), null);
        etetes(csipet, uLili, "Gyümölcs és zöldség", 0.4, maReggel.plusHours(2).plusMinutes(30), null);
        etetes(zsofi, uLili, "Akácág és lucerna", 35.0, maReggel.plusHours(3), null);

        LocalDateTime tegnap = ma.minusDays(1).atTime(8, 30);
        etetes(simba, uBence, "Marhahús", 7.0, tegnap, null);
        etetes(goliat, uBence, "Akácág és lucerna", 40.0, tegnap.plusMinutes(30), null);
        etetes(csikos, uBence, "Széna", 9.0, tegnap.plusMinutes(40), null);
        etetes(szuri, uEszter, "Nyúlhús", 4.5, tegnap.plusHours(1), null);
        etetes(irbisz, uEszter, "Bárányhús", 3.0, tegnap.plusHours(1).plusMinutes(15), "Kevesebbet evett a szokásosnál.");
        etetes(moha, uEszter, "Friss bambusz", 1.5, tegnap.plusHours(1).plusMinutes(30), null);
        etetes(hullam, uLili, "Szardella", 0.5, tegnap.plusHours(2), null);
        etetes(lolo, uLili, "Gyümölcs és zöldség", 0.4, tegnap.plusHours(2).plusMinutes(10), null);

        // --- Egészségügyi bejegyzések ---
        bejegyzes(tobias, uOrvos, ma.minusDays(20), "Ízületi gyulladás (bal mellső láb)",
                "Gyulladáscsökkentő kúra 14 napig, puha aljzat.", ma.plusDays(3));
        bejegyzes(kiara, uOrvos, ma.minusDays(38), "Érkezési vizsgálat – egészséges",
                "Oltások beadva, féreghajtás.", ma.plusDays(9));
        bejegyzes(irbisz, uOrvos, ma.minusDays(1), "Étvágytalanság",
                "Megfigyelés, vérvétel. Laboreredmény folyamatban.", ma.plusDays(2));
        bejegyzes(pipacs, uOrvos, ma.minusDays(90), "Éves szűrővizsgálat – egészséges", null, null);
        bejegyzes(raja, uOrvos, ma.minusDays(60), "Fogkő eltávolítása", "Altatásban elvégezve, szövődménymentes.", null);
        bejegyzes(mazsola, uOrvos, ma.minusDays(9), "Érkezési vizsgálat – egészséges", "Oltások beadva.", ma.plusDays(12));
        bejegyzes(potty, uOrvos, ma.minusDays(5), "Tojásrakás előtti ellenőrzés", "Vitaminpótlás.", ma.plusDays(30));
    }

    private FelhasznaloEntity felhasznalo(String felhnev, String jelszo, String nev, String email, JogEntity... jogok) {
        FelhasznaloEntity f = new FelhasznaloEntity();
        f.setFelhasznalonev(felhnev);
        f.setJelszo(passwordEncoder.encode(jelszo));
        f.setNev(nev);
        f.setEmail(email);
        f.setJogosultsagok(new HashSet<>(Arrays.asList(jogok)));
        return felhRepo.save(f);
    }

    private KifutoEntity kifuto(String nev, String zona, int kapacitas, String eghajlat, FelhasznaloEntity... gondozok) {
        KifutoEntity k = new KifutoEntity(nev, zona, kapacitas, eghajlat);
        k.setGondozok(new HashSet<>(Arrays.asList(gondozok)));
        return kifutoRepo.save(k);
    }

    private AllatEntity allat(String nev, String nem, LocalDate szuletes, LocalDate erkezes, FajEntity faj,
                              KifutoEntity kifuto, String megjegyzes, CimkeEntity... cimkek) {
        AllatEntity a = new AllatEntity();
        a.setNev(nev);
        a.setNem(nem);
        a.setSzuletesiDatum(szuletes);
        a.setErkezesDatum(erkezes);
        a.setFaj(faj);
        a.setKifuto(kifuto);
        a.setMegjegyzes(megjegyzes);
        a.setCimkek(new HashSet<>(Set.of(cimkek)));
        return allatRepo.save(a);
    }

    private void etetes(AllatEntity allat, FelhasznaloEntity gondozo, String takarmany, double kg,
                        LocalDateTime idopont, String megjegyzes) {
        EtetesEntity e = new EtetesEntity();
        e.setAllat(allat);
        e.setGondozo(gondozo);
        e.setTakarmany(takarmany);
        e.setMennyisegKg(kg);
        e.setIdopont(idopont);
        e.setMegjegyzes(megjegyzes);
        etetesRepo.save(e);
    }

    private void bejegyzes(AllatEntity allat, FelhasznaloEntity orvos, LocalDate datum, String diagnozis,
                           String kezeles, LocalDate kovetkezo) {
        EgeszsegugyiBejegyzesEntity b = new EgeszsegugyiBejegyzesEntity();
        b.setAllat(allat);
        b.setAllatorvos(orvos);
        b.setDatum(datum);
        b.setDiagnozis(diagnozis);
        b.setKezeles(kezeles);
        b.setKovetkezoVizsgalat(kovetkezo);
        bejegyzesRepo.save(b);
    }
}
