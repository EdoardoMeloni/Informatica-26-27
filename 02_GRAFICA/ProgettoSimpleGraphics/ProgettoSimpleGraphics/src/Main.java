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

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n==============================");
            System.out.println("       SISTEMA DOMOTICO");
            System.out.println("==============================");
            System.out.println("1. Casa 1");
            System.out.println("2. Casa 2");
            System.out.println("3. Appartamento");
            System.out.println("0. Esci");

            int scelta = leggiIntero("Seleziona casa: ");

            switch (scelta) {
                case 1:
                    entraInCasa("casa1");
                    break;
                case 2:
                    entraInCasa("casa2");
                    break;
                case 3:
                    entraInCasa("appartamento");
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Scelta non valida.");
            }
        }
    }

    static void entraInCasa(String casa) {

        nomeCasa = casa;
        sistema = new SistemaDomotico();

        fileDati = Paths.get(
                "C:/Users/74998764/Desktop/info/02_GRAFICA/ProgettoSimpleGraphics/ProgettoSimpleGraphics/dati/"
                        + nomeCasa + ".txt"
        );

        try {
            String percorso = "C:/Users/74998764/Desktop/info/02_GRAFICA/ProgettoSimpleGraphics/ProgettoSimpleGraphics/case/"
                    + nomeCasa + ".jpg";

            immagineCasa = new Picture(percorso);
            immagineCasa.draw();

        } catch (Exception e) {
            e.printStackTrace();
        }

        caricaDati();

        menuCasa();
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
            System.out.println("12. Cambia casa");
            System.out.println("0. Torna al menu principale");

            int scelta = leggiIntero("Scelta: ");

            switch (scelta) {
                case 1:
                    aggiungiLampadina();
                    break;
                case 2:
                    rimuoviLampadina();
                    break;
                case 3:
                    cercaLampadina();
                    break;
                case 4:
                    visualizzaLampadine();
                    break;
                case 5:
                    cambiaStato(true);
                    break;
                case 6:
                    cambiaStato(false);
                    break;
                case 7:
                    sistema.accendiTutte();
                    System.out.println("Tutte le lampadine accese.");
                    break;
                case 8:
                    sistema.spegniTutte();
                    System.out.println("Tutte le lampadine spente.");
                    break;
                case 9:
                    modificaLuminosita();
                    break;
                case 10:
                    modificaColore();
                    break;
                case 11:
                    System.out.println("Potenza attuale: "
                            + sistema.getPotenzaAttuale() + " W");
                    break;
                case 12:
                    salvaDati();
                    return;
                case 0:
                    salvaDati();
                    return;
                default:
                    System.out.println("Scelta non valida.");
            }

            salvaDati();
        }
    }

    static void aggiungiLampadina() {

        try {
            int x = leggiIntero("Coordinata X: ");
            int y = leggiIntero("Coordinata Y: ");
            int potenza = leggiIntero("Potenza: ");
            int wattaggio = leggiIntero("Wattaggio: ");

            System.out.print("Nome: ");
            String nome = input.nextLine();

            System.out.print("Colore: ");
            String colore = input.nextLine();

            Lampadina l = new Lampadina(potenza, wattaggio, x, y);
            l.setNome(nome);
            l.setColore(colore);

            if (sistema.add(l)) {
                System.out.println("Lampadina aggiunta.");
            } else {
                System.out.println("Impossibile aggiungere la lampadina.");
            }

        } catch (Exception e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    static void rimuoviLampadina() {

        System.out.print("Nome lampadina da rimuovere: ");
        String nome = input.nextLine();

        if (sistema.rimuovi(nome)) {
            System.out.println("Lampadina rimossa.");
        } else {
            System.out.println("Lampadina non trovata.");
        }
    }

    static void cercaLampadina() {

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
            e.printStackTrace();
        }
    }

    static void caricaDati() {

        try {
            if (!Files.exists(fileDati)) {
                System.out.println("File non trovato: " + fileDati.toAbsolutePath());
                return;
            }

            for (String riga : Files.readAllLines(fileDati)) {

                if (riga.trim().isEmpty()) {
                    continue;
                }

                String[] dati = riga.split(";");

                int x = Integer.parseInt(dati[0].trim());
                int y = Integer.parseInt(dati[1].trim());
                int potenza = Integer.parseInt(dati[2].trim());
                int wattaggio = Integer.parseInt(dati[3].trim());
                boolean accesa = Boolean.parseBoolean(dati[4].trim());
                String nome = dati[5].trim();
                String colore = dati[6].trim();
                int luminosita = Integer.parseInt(dati[7].trim());

                Lampadina l = new Lampadina(potenza, wattaggio, x, y);

                l.setNome(nome);
                l.setColore(colore);
                l.setLuminosita(luminosita);

                if (accesa) {
                    l.accendi();
                }

                sistema.add(l);
            }

            System.out.println("Lampadine caricate: " + sistema.getQuanteLampadine());

        } catch (Exception e) {
            e.printStackTrace();
        }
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