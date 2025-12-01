package com.marsol.sync;

import com.marsol.sync.infraestructure.adapter.SyncManager;
import com.marsol.sync.infraestructure.adapter.SyncSDKIntf;
import com.sun.jna.NativeLibrary;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
//@PropertySource("classpath:application-test.properties")
public class MainClass implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(MainClass.class);

    private final SyncSDKIntf sync = SyncManager.getInstance();
    public static void main(String[] args) {
        System.out.println("---");
        System.out.println(System.getProperty("java.library.path"));

        System.out.println("---");
        SpringApplication.run(MainClass.class, args);
    }

    @Override
    public void run(String... args) {
        logger.info("Aplicación iniciada correctamente.");
        sync.SDK_Initialize(); //

        try {
            NativeLibrary lib = NativeLibrary.getInstance("SyncSDK");
            System.out.println("✅ SDK cargado desde: " + lib.getFile().getAbsolutePath());
        } catch (Exception e) {
            System.err.println("❌ No se pudo cargar el SDK: " + e.getMessage());
        }

        // Si quieres hacer algo extra al iniciar, lo pones aquí.
    }

    @PreDestroy
    public void onExit() {
        logger.info("Cerrando aplicación, liberando SDK...");
        sync.SDK_Finalize(); // Finalizar UNA sola vez al cerrar
    }
}
