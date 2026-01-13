package org.example;

/**
 *  Esta clase instanciara los distintos objetos "Coche".
 */
public class Car implements Runnable{

    private final int carId;

    private final String carName;

    private final int priority;

    public Car (int id, String name, int priority){
        this.carId = id;
        this.carName = name;
        this.priority = priority;
    }

    @Override
    public void run(){

        //Iniciamos el hilo añadiendo la prioridad que se pase por parametro (ver clase main)
        Thread.currentThread().setPriority(priority);

        try{
            //La duracion de cada coche es aleatoria, ya que cada conductor puede ir pur un sitio o por otro
            int journayDuration = (int)(Math.random()*3000 + 2000)/1000;

            System.out.printf("Car " + this.carName + " has started its journey, estimated time: " + journayDuration + " seconds\n");

            Thread.sleep(journayDuration);

            System.out.printf("Car " + this.carName + " has arrived to the dealership. Ready to the next client\n");

        } catch (InterruptedException e){
            //Incluimos esta excepcion en caso de que se pare el viaje
            System.out.println("Car " + this.carName + " travel has been interrupted.\n");
            Thread.currentThread().interrupt();
        }

    }

    public int getCarId() {
        return carId;
    }

    public String getName() {
        return carName;
    }
}
