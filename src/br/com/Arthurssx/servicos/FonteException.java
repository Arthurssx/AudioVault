package br.com.Arthurssx.servicos;

// Erro na Audius ou na iTunes
public class FonteException extends RuntimeException {
    public FonteException(String mensagem) {
        super(mensagem);
    }

    public FonteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
