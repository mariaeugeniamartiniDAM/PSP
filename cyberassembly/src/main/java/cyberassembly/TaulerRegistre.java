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
    
}
