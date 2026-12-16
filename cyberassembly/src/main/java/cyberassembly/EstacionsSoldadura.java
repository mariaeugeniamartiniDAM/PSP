/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cyberassembly;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
 
/**
 * N estacions de soldadura idèntiques.
 *
 * Doble protecció (tal com demana l'enunciat):
 *  1. Semaphore comptador (aforament): controla QUANTS robots poden soldar alhora.
 *  2. synchronized: protegeix la cerca de la posició lliure dins l'array,
 *     perquè dos robots no triïn la mateixa estació física al mateix mil·lisegon.
 *
 * Extra (opció B): una estació pot quedar avariada. Invariant que ho fa possible:
 *     permisos del semàfor == estacions lliures I en bon estat
 * Per tant, avariar una estació lliure = consumir-ne un permís,
 * i reparar-la = tornar-lo (release).
 *
 * @author María Eugenia Martini
 */

public class EstacionsSoldadura {
     private final Semaphore places;
    private final int[] ocupant;        // 0 = lliure, >0 = id del robot que la fa servir
    private final boolean[] avariada;
    private final BlockingQueue<Integer> cuaAvaries = new LinkedBlockingQueue<>();

    public EstacionsSoldadura(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Cal almenys una estació");
        }
        this.places = new Semaphore(n, true); // fair: els robots entren per ordre d'arribada
        this.ocupant = new int[n];
        this.avariada = new boolean[n];
    }

    // ---------- Ús pels robots ----------

    /** Bloqueja fins que hi hagi una estació lliure i en retorna l'índex. */
    public int ocupar(int idRobot) throws InterruptedException {
        places.acquire();
        return reservarPosicio(idRobot);
    }

    /** Exclusió mútua ràpida: només cerca i marca, sense dormir mai a dins. */
    private synchronized int reservarPosicio(int idRobot) {
        for (int i = 0; i < ocupant.length; i++) {
            if (ocupant[i] == 0 && !avariada[i]) {
                ocupant[i] = idRobot;
                return i;
            }
        }
        // Amb l'invariant de dalt això no hauria de passar mai
        throw new IllegalStateException("Permís obtingut però cap estació lliure");
    }

    public void alliberar(int estacio) {
        synchronized (this) {
            ocupant[estacio] = 0;
        }
        places.release();
    }

    // ---------- Ús pel SensorAvariesTask i el TecnicManteniment ----------

    /**
     * Intenta avariar una estació LLIURE. Retorna el seu índex o -1 si totes
     * estaven ocupades/avariades durant el temps d'espera.
     */
    public int provocarAvaria() throws InterruptedException {
        if (!places.tryAcquire(500, TimeUnit.MILLISECONDS)) {
            return -1;
        }
        // NO fem release(): el permís queda retirat fins que es reparï l'estació
        int estacio = marcarAvariada();
        cuaAvaries.add(estacio);
        return estacio;
    }

    private synchronized int marcarAvariada() {
        for (int i = 0; i < ocupant.length; i++) {
            if (ocupant[i] == 0 && !avariada[i]) {
                avariada[i] = true;
                return i;
            }
        }
        throw new IllegalStateException("Permís obtingut però cap estació lliure");
    }

    /** El tècnic espera (bloquejat) fins que hi hagi una avaria pendent. */
    public int esperarAvaria() throws InterruptedException {
        return cuaAvaries.take();
    }

    public void reparar(int estacio) {
        synchronized (this) {
            avariada[estacio] = false;
        }
        places.release(); // l'estació torna a comptar a l'aforament
    }

    // ---------- Dashboard ----------

    public synchronized int ocupades() {
        int n = 0;
        for (int id : ocupant) {
            if (id != 0) n++;
        }
        return n;
    }

    public synchronized int avariades() {
        int n = 0;
        for (boolean a : avariada) {
            if (a) n++;
        }
        return n;
    }

    public int total() {
        return ocupant.length;
    }

    /** Instantània consistent de totes les estacions (una sola secció crítica). */
    public synchronized String descripcio() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ocupant.length; i++) {
            String estat = avariada[i] ? "AVARIADA" : (ocupant[i] == 0 ? "lliure" : "R" + ocupant[i]);
            sb.append("[E").append(i + 1).append(": ").append(estat).append("] ");
        }
        return sb.toString().trim();
    }
}
