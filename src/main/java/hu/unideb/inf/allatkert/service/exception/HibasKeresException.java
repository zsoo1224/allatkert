package hu.unideb.inf.allatkert.service.exception;

/** 400 – az üzleti szabályoknak nem megfelelő kérés (pl. megtelt kifutó). */
public class HibasKeresException extends RuntimeException {

    public HibasKeresException(String uzenet) {
        super(uzenet);
    }
}
