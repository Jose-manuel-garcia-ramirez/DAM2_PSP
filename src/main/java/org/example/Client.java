package org.example;

public class Client {

    String name;

    public Client(String clientName){
        this.name = clientName;
    }

    public String getName(){
        return name;
    }

    @Override
    public String toString(){
        return "Client: " + name;
    }
}
