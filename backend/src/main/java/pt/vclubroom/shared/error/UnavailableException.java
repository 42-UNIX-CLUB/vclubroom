package pt.vclubroom.shared.error;

/** 503: a feature this server isn't configured for. Nothing the caller can fix. */
public class UnavailableException extends DomainException {

    public UnavailableException(String code, String message) {
        super(code, message);
    }
}
