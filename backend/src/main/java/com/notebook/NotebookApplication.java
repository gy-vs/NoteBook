package com.notebook;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.notebook.mapper")
public class NotebookApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotebookApplication.class, args);
        System.out.println();
        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║                                                ║");
        System.out.println("║      ✓ Startup Success - NoteBook Backend      ║");
        System.out.println("║                                                ║");
        System.out.println("║      Backend API: http://localhost:9999/api    ║");
        System.out.println("║      Health:      http://localhost:9999/api/health");
        System.out.println("║                                                ║");
        System.out.println("╚════════════════════════════════════════════════╝");
        System.out.println();
    }
}
