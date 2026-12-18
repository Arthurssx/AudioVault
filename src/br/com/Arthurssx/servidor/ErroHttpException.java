package br.com.Arthurssx.servidor;

// Erro mostrado para o usuário
class ErroHttpException extends RuntimeException {
    private final int status;

    ErroHttpException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    int getStatus() {
        return status;
    }
}
