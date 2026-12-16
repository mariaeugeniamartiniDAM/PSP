package cyberassembly;

import java.util.concurrent.ThreadLocalRandom;

/**
 * EXTRA OPCIÓ B. Fil DIMONI (setDaemon(true)) que genera avaries aleatòries
 * a les estacions de soldadura. Com que és dimoni, no impedeix que la JVM
 * acabi quan ja no queda cap fil d'usuari actiu.
 *
 * @author María Eugenia Martini
 */
public class SensorAvariesTask implements Runnable {
    
    private final EstacionsSoldadura estacions;
    
    public SensorAvariesTask(EstacionsSoldadura estacions) {
        this.estacions = estacions;
    }
    
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(2000, 4000));
                int estacio = estacions.provocarAvaria();
                if (estacio >= 0) {
                    System.out.println("!!! [Sensor] AVARIA a l'estació E" + (estacio + 1));
                }
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
}
