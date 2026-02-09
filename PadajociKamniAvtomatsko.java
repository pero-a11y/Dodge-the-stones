import java.util.Scanner;
import java.io.IOException;

public class PadajociKamniAvtomatsko extends Thread {
    private static final String[][] igralnoPolje = new String[10][20];
    private static volatile boolean zivost = true;
    private static int pozicijaIgralca = 9;
    private static int tocke = 0;
    private static double tezavnost;
    private static final Object kljuc = new Object();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 20; j++) {
                igralnoPolje[i][j] = " ";
            }
        }

        igralnoPolje[9][pozicijaIgralca] = "I";

        System.out.println("Vnesite težavnost igre (od 1 do 3):");
        System.out.println("1. lahko  - 10% verjetnost pojavitve kamna");
        System.out.println("2. srednje - 20% verjetnost pojavitve kamna");
        System.out.println("3. težko - 30% verjetnost pojavitve kamna");

        if (sc.hasNextDouble()) {
            tezavnost = sc.nextDouble();
        } else {
            tezavnost = 1;
        }
        sc.nextLine();

        izpisiPolje();

        PadajociKamniAvtomatsko avtomatskiThread = new PadajociKamniAvtomatsko();
        avtomatskiThread.setDaemon(true);
        avtomatskiThread.start();

        Thread vnosThread = new Thread(() -> {
            try {
                while (zivost) {
                    if (System.in.available() > 0) {
                        int input = System.in.read();
                        char akcija = (char) input;

                        synchronized (kljuc) {
                            if (!zivost) break;

                            igralnoPolje[9][pozicijaIgralca] = " ";

                            if (akcija == 'a' && pozicijaIgralca > 0) {
                                pozicijaIgralca--;
                            } else if (akcija == 'd' && pozicijaIgralca < 19) {
                                pozicijaIgralca++;
                            }

                            if (igralnoPolje[9][pozicijaIgralca].equals("O")) {
                                koncajIgro();
                                break;
                            }

                            igralnoPolje[9][pozicijaIgralca] = "I";
                            izpisiPolje();
                        }
                    }
                    Thread.sleep(50);
                }
            } catch (IOException | InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        vnosThread.setDaemon(true);
        vnosThread.start();

        try {
            avtomatskiThread.join();
            vnosThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        sc.close();
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000);

            while (zivost) {
                Thread.sleep(1000);

                synchronized (kljuc) {
                    if (!zivost) break;

                    for (int i = 9; i >= 0; i--) {
                        for (int j = 0; j < 20; j++) {
                            if (i == 0) {
                                igralnoPolje[i][j] = generirajKamen();
                            } else {
                                igralnoPolje[i][j] = igralnoPolje[i - 1][j];
                            }
                        }
                    }

                    if (igralnoPolje[9][pozicijaIgralca].equals("O")) {
                        koncajIgro();
                        break;
                    }

                    igralnoPolje[9][pozicijaIgralca] = "I";
                    tocke++;
                    izpisiPolje();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void koncajIgro() {
        zivost = false;
        igralnoPolje[9][pozicijaIgralca] = "X";
        izpisiPolje();
        System.out.println("KONEC IGRE");
        System.out.println("Zadel te je kamen! Tvoj rezultat: " + tocke + " točk");
    }

    private static String generirajKamen() {
        double verjetnost = 0.1;
        if (tezavnost == 2) verjetnost = 0.2;
        else if (tezavnost == 3) verjetnost = 0.3;

        return (Math.random() < verjetnost) ? "O" : " ";
    }

    private static void izpisiPolje() {
        System.out.print("\033[H\033[2J");
        System.out.flush();

        System.out.println("+--------------------+");
        System.out.println("| Točke: " + tocke);
        System.out.println("+--------------------+");

        for (int i = 0; i < 10; i++) {
            System.out.print("| ");
            for (int j = 0; j < 20; j++) {
                System.out.print(igralnoPolje[i][j]);
            }
            System.out.println(" |");
        }
        System.out.println("+--------------------+");
    }
}