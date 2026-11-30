package parking;

import java.util.ArrayList;
import java.util.List;

public class Nivel4Monitor {

    static final int PLAZAS = 3;
    static final int NUM_COCHESTOTAL = 8;
    static final int PRECIO = 2;

    static class Parking {
        private int libres = PLAZAS;
        private int recaudado = 0;

        // TODO 4a: entrar() con bucle while + wait()
        public synchronized boolean entrar() throws InterruptedException {
            while (libres == 0) {
                wait();
            }
            libres--;
            return true;
        }

        // TODO 4b: salir() con incrementos, suma y notifyAll()
        public synchronized void salir(int euros) {
            libres++;
            recaudado += euros;
            notifyAll();
        }

        // TODO 4c: Getters sincronizados
        public synchronized int getLibres() {
            return libres;
        }

        public synchronized int getRecaudado() {
            return recaudado;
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
            try {
                Util.log(getName() + " llega a la barrera. Plazas libres: " + parking.getLibres());

                if (parking.entrar()) {
                    Util.log(getName() + " ENTRA. Plazas libres: " + parking.getLibres());
                    Util.dormir(100);

                    parking.salir(PRECIO);
                    Util.log(getName() + " SALE. Plazas libres: " + parking.getLibres());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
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

        System.out.println("===== CIERRE DEL NIVEL 4 =====");
        boolean plazasOk = (parking.getLibres() == PLAZAS);
        boolean cajaOk = (parking.getRecaudado() == NUM_COCHESTOTAL * PRECIO);

        if (plazasOk) {
            System.out.println("OK: El parking ha quedado vacío correctamente.");
        } else {
            System.out.println("ERROR: Inconsistencia en las plazas.");
        }

        if (cajaOk) {
            System.out.println("OK: La caja cuadra.");
        } else {
            System.out.println("ERROR: La caja no cuadra.");
        }
    }
}