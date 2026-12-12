public class PotenzaNonValidaException extends Exception {

    public PotenzaNonValidaException() {
        super("Potenza non valida (deve essere tra 1 e 100)");
    }
}