package Presentation_layer;

import Config.AppConfig;

public class Main {
    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        System.out.println("Лаборатория: " + config.getLabName());
    }
}
