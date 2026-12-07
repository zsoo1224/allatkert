package hu.unideb.inf.allatkert.service.exception;

/** 404 – a keresett rekord nem létezik. */
public class NemTalalhatoException extends RuntimeException {

    public NemTalalhatoException(String mi, Long id) {
        super("Nem található " + mi + " ezzel az azonosítóval: " + id);
    }
}
