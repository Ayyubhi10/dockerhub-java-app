package com.example;

public class App {

    public static String getMessage() {
        return "Hello from Java application in Docker!";
    }

    public static int add(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        System.out.println(getMessage());
        System.out.println("Addition: " + add(10, 20));
    }
}