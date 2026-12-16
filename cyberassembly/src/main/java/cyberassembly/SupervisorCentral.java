package cyberassembly;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Supervisor Central: coordina la seguretat de la fàbrica.
 *
 * És, a la vegada:
 *  - un monitor (mètodes synchronized + wait/notifyAll) que els robots consulten, i
 *  - una tasca (Runnable) que genera alertes de "Superescalfament" periòdiques.
 *
 * @author María Eugenia Martini
 */

public class SupervisorCentral implements Runnable {

    private boolean alertaActiva = false;

    /** Els robots queden pausats aquí mentre l'alerta estigui activa. */
    public synchronized void esperarFinsResolucio() throws InterruptedException {
        while (alertaActiva) {
            wait();
        }
    }

    public synchronized boolean isAlertaActiva() {
        return alertaActiva;
    }

    public synchronized void activarAlerta() {
        alertaActiva = true;
        System.out.println("*** [Supervisor] ALERTA DE SUPERESCALFAMENT: els robots es pausen ***");
    }

    public synchronized void resoldreAlerta() {
        if (alertaActiva) {
            alertaActiva = false;
            System.out.println("*** [Supervisor] Alerta resolta: els robots reprenen l'activitat ***");
        }
        notifyAll();
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(3000, 5000));
                activarAlerta();
                Thread.sleep(ThreadLocalRandom.current().nextInt(1500, 2500));
                resoldreAlerta();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            resoldreAlerta(); // mai deixem robots pausats si ens aturen en ple incident
        }
    }   
}
