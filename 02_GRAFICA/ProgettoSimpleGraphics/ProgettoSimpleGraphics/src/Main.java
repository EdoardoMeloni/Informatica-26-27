
//MELONI, BELMOQUADDEM, SHIBBA
import graphics.Picture;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

    static Scanner input = new Scanner(System.in);
    static SistemaDomotico sistema;
    static String nomeCasa;
    static Path fileDati;
    static Picture immagineCasa;
    static final String CARTELLA = trovaCartella();

    static String trovaCartella() {

        String[] possibili = {
                "",
                "ProgettoSimpleGraphics/",
                "ProgettoSimpleGraphics/ProgettoSimpleGraphics/",
                "02_GRAFICA/ProgettoSimpleGraphics/ProgettoSimpleGraphics/"
        };

        for (String p : possibili) {
            if (Files.isDirectory(Paths.get(p + "case"))) {
                return p;
            }
        }

        return "";
    }

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n==============================");
            System.out.println("       SISTEMA DOMOTICO");
            System.out.println("==============================");
            System.out.println("1. Casa 1");
            System.out.println("0. Esci");

            int scelta = leggiIntero("Seleziona casa: ");

            switch (scelta) {
                case 1:
                    entraInCasa("casa1");
                    break;
                case 0:
                    System.exit(0);
                    break;
                default:
                    System.out.println("Scelta non valida.");
            }
        }
    }

    static void entraInCasa(String casa) {

        nomeCasa = casa;
        sistema = new SistemaDomotico();
        immagineCasa = null;

        fileDati = Paths.get(CARTELLA + "dati/" + nomeCasa + ".txt");

        try {
            immagineCasa = new Picture(CARTELLA + "case/" + nomeCasa + ".jpg");
            immagineCasa.draw();

        } catch (Exception e) {
            System.out.println("Immagine non caricata: " + e.getMessage());
        }

        caricaDati();

        menuCasa();

        sistema.svuota();
    }

    static void menuCasa() {

        while (true) {

            System.out.println("\n==============================");
            System.out.println("       " + nomeCasa);
            System.out.println("==============================");
            System.out.println("Lampadine: " + sistema.getQuanteLampadine());

            System.out.println("\n1. Aggiungi lampadina");
            System.out.println("2. Rimuovi lampadina");
            System.out.println("3. Cerca lampadina");
            System.out.println("4. Visualizza lampadine");
            System.out.println("5. Accendi lampadina");
            System.out.println("6. Spegni lampadina");
            System.out.println("7. Accendi tutte");
            System.out.println("8. Spegni tutte");
            System.out.println("9. Modifica luminosità");
            System.out.println("10. Modifica colore");
            System.out.println("11. Potenza attuale");
            System.out.println("0. Torna al menu principale");

            int scelta = leggiIntero("Scelta: ");

            switch (scelta) {
                case 1:
                    aggiungiLampadina();
                    salvaDati();
                    break;
                case 2:
                    rimuoviLampadina();
                    salvaDati();
                    break;
                case 3:
                    cercaLampadina();
                    break;
                case 4:
                    visualizzaLampadine();
                    break;
                case 5:
                    cambiaStato(true);
                    salvaDati();
                    break;
                case 6:
                    cambiaStato(false);
                    salvaDati();
                    break;
                case 7:
                    sistema.accendiTutte();
                    System.out.println("Tutte le lampadine accese.");
                    salvaDati();
                    break;
                case 8:
                    sistema.spegniTutte();
                    System.out.println("Tutte le lampadine spente.");
                    salvaDati();
                    break;
                case 9:
                    modificaLuminosita();
                    salvaDati();
                    break;
                case 10:
                    modificaColore();
                    salvaDati();
                    break;
                case 11:
                    System.out.println("Potenza attuale: "
                            + sistema.getPotenzaAttuale() + " W");
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Scelta non valida.");
            }
        }
    }

    static void aggiungiLampadina() {

        Lampadina l = null;

        try {
            int x = leggiIntero("Coordinata X: ");
            int y = leggiIntero("Coordinata Y: ");
            int potenza = leggiIntero("Potenza: ");
            int wattaggio = leggiIntero("Wattaggio: ");

            if (wattaggio <= 0) {
                System.out.println("Il wattaggio deve essere maggiore di 0.");
                return;
            }

            System.out.print("Nome: ");
            String nome = input.nextLine().trim();

            if (nome.isEmpty()) {
                System.out.println("Il nome non può essere vuoto.");
                return;
            }

            if (sistema.cerca(nome) != null) {
                System.out.println("Esiste già una lampadina con questo nome.");
                return;
            }

            System.out.print("Colore: ");
            String colore = input.nextLine();

            l = new Lampadina(potenza, wattaggio, x, y);
            l.setNome(nome);
            l.setColore(colore);

            if (sistema.add(l)) {
                System.out.println("Lampadina aggiunta.");
            } else {
                l.elimina();
                System.out.println("Impossibile aggiungere la lampadina (sistema pieno).");
            }

        } catch (Exception e) {
            if (l != null) {
                l.elimina();
            }
            System.out.println("Errore: " + e.getMessage());
        }
    }

    static boolean mostraNomi() {

        String[] elenco = sistema.getElencoLampadine();

        if (elenco.length == 0) {
            System.out.println("Nessuna lampadina presente.");
            return false;
        }

        System.out.println("\nLampadine disponibili:");

        for (String nome : elenco) {
            Lampadina l = sistema.cerca(nome);
            String stato = "spenta";

            if (l.isAccesa()) {
                stato = "accesa";
            }

            System.out.println("- " + nome + " (" + stato + ", " + l.getColore() + ")");
        }

        System.out.println();
        return true;
    }

    static void rimuoviLampadina() {

        if (!mostraNomi()) {
            return;
        }

        System.out.print("Nome lampadina da rimuovere: ");
        String nome = input.nextLine();

        if (sistema.rimuovi(nome)) {
            System.out.println("Lampadina rimossa.");
        } else {
            System.out.println("Lampadina non trovata.");
        }
    }

    static void cercaLampadina() {

        if (!mostraNomi()) {
            return;
        }

        System.out.print("Nome lampadina: ");
        String nome = input.nextLine();

        Lampadina l = sistema.cerca(nome);

        if (l != null) {
            System.out.println(l);
        } else {
            System.out.println("Lampadina non trovata.");
        }
    }

    static void visualizzaLampadine() {

        System.out.println("\n--- LAMPADINE ---");

        String[] elenco = sistema.getElencoLampadine();

        if (elenco.length == 0) {
            System.out.println("Nessuna lampadina presente.");
            return;
        }

        for (String nome : elenco) {
            Lampadina l = sistema.cerca(nome);
            System.out.println(l);
        }
    }

    static void cambiaStato(boolean accendi) {

        if (!mostraNomi()) {
            return;
        }

        System.out.print("Nome lampadina: ");
        String nome = input.nextLine();

        Lampadina l = sistema.cerca(nome);

        if (l == null) {
            System.out.println("Lampadina non trovata.");
            return;
        }

        if (accendi) {
            l.accendi();
            System.out.println("Lampadina accesa.");
        } else {
            l.spegni();
            System.out.println("Lampadina spenta.");
        }
    }

    static void modificaLuminosita() {

        if (!mostraNomi()) {
            return;
        }

        System.out.print("Nome lampadina: ");
        String nome = input.nextLine();

        Lampadina l = sistema.cerca(nome);

        if (l == null) {
            System.out.println("Lampadina non trovata.");
            return;
        }

        int luminosita = leggiIntero("Nuova luminosità (0-100): ");

        try {
            l.setLuminosita(luminosita);
            System.out.println("Luminosità modificata.");
        } catch (Exception e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    static void modificaColore() {

        if (!mostraNomi()) {
            return;
        }

        System.out.print("Nome lampadina: ");
        String nome = input.nextLine();

        Lampadina l = sistema.cerca(nome);

        if (l == null) {
            System.out.println("Lampadina non trovata.");
            return;
        }

        System.out.print("Nuovo colore: ");
        String colore = input.nextLine();

        try {
            l.setColore(colore);
            System.out.println("Colore modificato.");
        } catch (Exception e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    static void salvaDati() {

        try {
            StringBuilder dati = new StringBuilder();

            for (String nome : sistema.getElencoLampadine()) {

                Lampadina l = sistema.cerca(nome);

                dati.append(l.getX()).append(";")
                        .append(l.getY()).append(";")
                        .append(l.getPotenza()).append(";")
                        .append(l.getWattaggio()).append(";")
                        .append(l.isAccesa()).append(";")
                        .append(l.getNome()).append(";")
                        .append(l.getColore()).append(";")
                        .append(l.getLuminosita())
                        .append(System.lineSeparator());
            }

            Files.createDirectories(fileDati.getParent());
            Files.writeString(fileDati, dati.toString());

        } catch (Exception e) {
            System.out.println("Errore nel salvataggio: " + e.getMessage());
        }
    }

    static void caricaDati() {

        if (!Files.exists(fileDati)) {
            System.out.println("File non trovato: " + fileDati.toAbsolutePath());
            return;
        }

        java.util.List<String> righe;

        try {
            righe = Files.readAllLines(fileDati);
        } catch (Exception e) {
            System.out.println("Errore nella lettura del file: " + e.getMessage());
            return;
        }

        for (String riga : righe) {

            if (riga.trim().isEmpty()) {
                continue;
            }

            Lampadina l = null;

            try {
                String[] dati = riga.split(";");

                int x = Integer.parseInt(dati[0].trim());
                int y = Integer.parseInt(dati[1].trim());
                int potenza = Integer.parseInt(dati[2].trim());
                int wattaggio = Integer.parseInt(dati[3].trim());
                boolean accesa = Boolean.parseBoolean(dati[4].trim());
                String nome = dati[5].trim();
                String colore = dati[6].trim();
                int luminosita = Integer.parseInt(dati[7].trim());

                l = new Lampadina(potenza, wattaggio, x, y);

                l.setNome(nome);
                l.setColore(colore);
                l.setLuminosita(luminosita);

                if (accesa) {
                    l.accendi();
                }

                if (!sistema.add(l)) {
                    l.elimina();
                    System.out.println("Riga ignorata (duplicata o sistema pieno): " + riga);
                }

            } catch (Exception e) {
                if (l != null) {
                    l.elimina();
                }
                System.out.println("Riga non valida ignorata: " + riga);
            }
        }

        System.out.println("Lampadine caricate: " + sistema.getQuanteLampadine());
    }

    static int leggiIntero(String messaggio) {

        while (true) {
            try {
                System.out.print(messaggio);
                return Integer.parseInt(input.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero valido.");
            }
        }
    }
}
