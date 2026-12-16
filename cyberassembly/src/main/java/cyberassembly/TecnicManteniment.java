package cyberassembly;

import java.util.concurrent.ThreadLocalRandom;

/**
 * EXTRA OPCIÓ B. Fil tècnic (fil d'usuari normal): espera una avaria,
 * la repara i reactiva l'estació.
 * 
 * @author María Eugenia Martini
 */

public class TecnicManteniment implements Runnable {
    
    private final EstacionsSoldadura estacions;
    
    public TecnicManteniment(EstacionsSoldadura estacions) {
        this.estacions = estacions;
    }
    
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                int estacio = estacions.esperarAvaria(); // bloquejat fins que hagi feina
                System.out.println("[Tècnic] va a reparar l'estació E" + (estacio +1));
                Thread.sleep(ThreadLocalRandom.current().nextInt(1000, 2000));
                estacions.reparar(estacio);
                System.out.println("[Tècnic] estació E" + (estacio + 1) + " reparada i reactivada");
            }
        
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
