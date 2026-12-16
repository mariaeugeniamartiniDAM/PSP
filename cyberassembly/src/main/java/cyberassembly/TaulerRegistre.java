/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cyberassembly;

import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tauler de Registre Central. Encara que hi hagi diverses estacions soldant
 * en paral·lel, signar el certificat de qualitat és exclusiu: un sol robot a la
 * vegada. Es protegeix amb un Semaphore(1) (semàfor binari / mutex).
 * 
 * @author María Eugenia Martini
 */
public class TaulerRegistre {
    private final Semaphore mutex = new Semaphore(1, true);

    // AtomicInteger perquè el dashboard el llegeix sense agafar el mutex
    private final AtomicInteger certificats = new AtomicInteger(0);

    public void signarCertificat(int idRobot, int cotxe) throws InterruptedException {
        mutex.acquire();
        try {
            System.out.println("  [Tauler] R" + idRobot + " signa el certificat del cotxe #" + cotxe);
            Thread.sleep(ThreadLocalRandom.current().nextInt(150, 300)); // temps de signatura
            certificats.incrementAndGet();
        } finally {
            mutex.release(); // sempre s'allibera, encara que hi hagi una interrupció
        }
    }

    public int getCertificats() {
        return certificats.get();
    }
}
