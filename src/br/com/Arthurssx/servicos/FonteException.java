package br.com.Arthurssx.servicos;

// Quando a Audius ou a iTunes não respondem
public class FonteException extends RuntimeException {
    public FonteException(String mensagem) {
        super(mensagem);
    }

    public FonteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
