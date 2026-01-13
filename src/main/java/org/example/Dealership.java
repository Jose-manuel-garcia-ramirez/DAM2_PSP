package org.example;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Dealership {
    private static final int NUM_CARS = 4;
    private static final int NUM_CLIENTS = 6;

    //Creamos un semaforo con 4 entradas (numero de coches) y ponemos la "justicia" en true, para usar metodo FIFO
    private static final Semaphore carSemaphore = new Semaphore(NUM_CARS, true);

    // Array para controlar disponibilidad de cada coche
    private static final boolean[] availableCar = new boolean[NUM_CLIENTS];
    private static final Lock lock = new ReentrantLock(); // Para acceso thread-safe

    private static final Car[] cars = {
            new Car(1, "Ferrari (High Priority)", Thread.MAX_PRIORITY),     // Prioridad 10
            new Car(2, "BMW (Medium Priority)", Thread.NORM_PRIORITY + 1),   // Prioridad 6
            new Car(3, "Toyota (Normal Priority)", Thread.NORM_PRIORITY),   // Prioridad 5
            new Car(4, "Fiat (Low Priority)", Thread.MIN_PRIORITY)         // Prioridad 1
    };

    // Inicializar todos los coches como disponibles
    static {
        for (int i = 0; i < NUM_CARS; i++) {
            availableCar[i] = true;
        }
    }

    public static void main(String[] args) {
        System.out.println("START: Dealership open with " + NUM_CARS +
                " cars and " + NUM_CLIENTS + " clients\n");

        for (int i = 0; i < NUM_CLIENTS; i++) {
            final int clientId = i;
            Thread clientThread = new Thread(() -> attendClient(clientId));
            clientThread.start();
        }
    }

    private static void attendClient(int clientId) {
        String clientName = "Client-" + (clientId + 1);

        try {
            System.out.println(clientName + " arrives to dealership and awaits to a new client...");

            carSemaphore.acquire();
            System.out.println(clientName + " ADQUIRED car. Available cars: " + carSemaphore.availablePermits());
            //Log para mostrar cuando esta funcionando el semaforo

            Car asignedCar = obtainAvailableCar();

            // Verificamos la asignacion
            if (asignedCar == null) {
                System.out.println("Critical error: there is not available cars for " + clientName +"\n");
                carSemaphore.release();
                return;
            }

            System.out.println(clientName + " already get " +
                    asignedCar.getName() + ". Available cars: " +
                    carSemaphore.availablePermits()+ "\n");

            Thread travel = new Thread(asignedCar);
            travel.start();
            travel.join();

            freeCar(asignedCar);
            carSemaphore.release();

            System.out.println(clientName + " finished. Cars available: " + (carSemaphore.availablePermits() + 1) + "\n");

        } catch (InterruptedException e) {
            System.out.println("Action interrumped for " + clientName + "\n");
            Thread.currentThread().interrupt();
        }
    }

    private static Car obtainAvailableCar() {
        lock.lock();
        try {
            for (int i = 0; i < NUM_CARS; i++) {
                if (availableCar[i]) {
                    availableCar[i] = false; // Marcar como no disponible
                    return cars[i];
                }
            }
            return null; // No hay coches disponibles (esto no debería pasar por el semáforo)
        } finally {
            lock.unlock(); // Siempre liberar el lock
        }
    }

    private static void freeCar(Car car) {
        //metodo para gestionar la liberacion de los distintos coches
        lock.lock();
        try {
            int index = car.getCarId() - 1; // Asumiendo que ID 1 = índice 0
            if (index >= 0 && index < NUM_CARS) {
                availableCar[index] = true;
            }
        } finally {
            lock.unlock();
        }
    }
}