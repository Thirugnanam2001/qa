package com.hardware.qa.cli;

import com.hardware.qa.service.HardwareService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Scanner;

@Component
public class ChatCli implements CommandLineRunner {
    private final HardwareService service;
    public ChatCli(HardwareService s) { this.service = s; }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Hardware Q&A Assistant. Type 'exit' to quit.");
        System.out.println("Try: 'How much RAM do I have?' / 'Is my SSD NVMe?' / 'What GPU?'");
        while (true) {
            System.out.print("\n> ");
            String q = sc.nextLine().trim();
            if (q.equalsIgnoreCase("exit") || q.equalsIgnoreCase("quit")) break;
            if (q.isEmpty()) continue;
            try {
                System.out.println(service.answer(q));
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye.");
    }
}