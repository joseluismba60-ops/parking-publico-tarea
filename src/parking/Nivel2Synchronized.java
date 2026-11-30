package parking;

import java.util.ArrayList;
import java.util.List;

public class Nivel2Synchronized {

    static final int PLAZAS = 3;
    static final int NUM_COCHESTOTAL = 8;

    static class Parking {
        private int libres = PLAZAS;

        // TODO 2a: Haz que entrar() sea synchronized
        public synchronized boolean entrar() {
            if (libres > 0) {
                Util.dormir(5);
                libres--;
                return true;
            }
            return false;
        }

        // TODO 2b: Haz que salir() sea synchronized
        public synchronized void salir() {
            libres++;
        }

        // TODO 2c: Haz que getLibres() sea synchronized
        public synchronized int getLibres() {
            return libres;
        }
    }

    static class Coche extends Thread {
        private final Parking parking;

        public Coche(String nombre, Parking parking) {
            super(nombre);
            this.parking = parking;
        }

        @Override
        public void run() {
            Util.log(getName() + " llega a la barrera. Plazas libres: " + parking.getLibres());

            if (parking.entrar()) {
                Util.log(getName() + " ENTRA. Plazas libres: " + parking.getLibres());
                Util.dormir(100);

                parking.salir();
                Util.log(getName() + " SALE. Plazas libres: " + parking.getLibres());
            } else {
                Util.log(getName() + " se va: PARKING LLENO.");
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Parking parking = new Parking();
        List<Coche> coches = new ArrayList<>();

        for (int i = 1; i <= NUM_COCHESTOTAL; i++) {
            coches.add(new Coche("Coche-" + i, parking));
        }

        for (Coche c : coches) {
            c.start();
        }

        for (Coche c : coches) {
            c.join();
        }

        System.out.println("===== CIERRE DEL NIVEL 2 =====");
        if (parking.getLibres() == PLAZAS) {
            System.out.println("OK: El parking ha quedado vacío correctamente.");
        } else {
            System.out.println("ERROR: Inconsistencia en las plazas.");
        }
    }
}