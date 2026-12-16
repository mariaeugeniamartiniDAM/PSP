/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cyberassembly;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;


/**
 * Buffer limitat productor/consumidor entre els AGVs (productos) i els Robots (consumidors).
 * Sincronització: ReentrantLock + dues Conditions explícites-
 *  - cintaNoPlena: ela AGVs esperen a quan la cinta està plena.
 *  - cintaNoBuida: els robots esperen a quan la cinta està buida
 * 
 * @author María Eugenia Martini
 */
public class CintaTransportadora {
    
    private final Queue<Bateria> bateries = new ArrayDeque<>();
    private final int capacitat;
    
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition cintaNoPlena = lock.newCondition();
    private final Condition cintaNoBuida = lock.newCondition();
    
    // Compadors per a l'informe final (es modifiquen sempre amb el lock agafat)
    private int totalPosades = 0;
    private int totalAgafades = 0;
    
    public CintaTransportadora(int capacitat){
        if (capacitat <=0) {
            throw new IllegalArgumentException("La capacitat de la cinta ha de ser major a 0");  
        }
        this.capacitat = capacitat;
    }   
    
    // Un AGV carrega una bateria. Es bloqueja mentre la cinta estigui plena.
    public void posar(Bateria b) throws InterruptedException{
        lock.lockInterruptibly();
        try {
            while (bateries.size() == capacitat) {
                cintaNoPlena.await();
            }
            bateries.add(b);
            totalPosades++;
            cintaNoBuida.signal();
        }
        finally {
            lock.unlock();
        }
    }
    
    // Un robot agafa una bateria. Es bloqueka mentre la cinta estigui buida.
     public Bateria agafar() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (bateries.isEmpty()) {
                cintaNoBuida.await();
            }
            Bateria b = bateries.poll();
            totalAgafades++;
            cintaNoPlena.signal();
            return b;
        } finally {
            lock.unlock();
        }
    }
    public int mida() {
        lock.lock();
        try {
            return bateries.size();
        } finally {
            lock.unlock();
        }
    }

    public int getCapacitat() {
        return capacitat;
    }

    public int getTotalPosades() {
        lock.lock();
        try {
            return totalPosades;
        } finally {
            lock.unlock();
        }
    }

    public int getTotalAgafades() {
        lock.lock();
        try {
            return totalAgafades;
        } finally {
            lock.unlock();
        }
    }
}
