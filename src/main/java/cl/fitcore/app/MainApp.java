package cl.fitcore.app;

import cl.fitcore.controller.MainController;
import cl.fitcore.persistence.dao.SocioDAO;
import cl.fitcore.persistence.dao.SuscripcionDAO;
import cl.fitcore.persistence.dao.jdbc.SocioDAOJdbc;
import cl.fitcore.persistence.dao.jdbc.SuscripcionDAOJdbc;
import cl.fitcore.repository.SocioRepository;
import cl.fitcore.repository.SuscripcionRepository;
import cl.fitcore.service.SocioService;
import cl.fitcore.service.SuscripcionService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Clase principal de inicio de la aplicación de escritorio JavaFX FitCore 24/7 (IE 2.1.1).
 * Realiza el ensamblaje de dependencias entre DAO, Repository, Service y Controller.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        SocioDAO socioDAO = new SocioDAOJdbc();
        SuscripcionDAO suscripcionDAO = new SuscripcionDAOJdbc();

        SocioRepository socioRepository = new SocioRepository(socioDAO);
        SuscripcionRepository suscripcionRepository = new SuscripcionRepository(suscripcionDAO);

        SocioService socioService = new SocioService(socioRepository);
        SuscripcionService suscripcionService = new SuscripcionService(suscripcionRepository, socioRepository);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/fitcore/view/main-view.fxml"));
        loader.setControllerFactory(controllerClass -> {
            if (controllerClass == MainController.class) {
                return new MainController(suscripcionService, socioService);
            }
            try {
                return controllerClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("No se pudo instanciar el controlador: " + controllerClass.getName(), e);
            }
        });

        Parent root = loader.load();
        Scene scene = new Scene(root, 1080, 680);
        scene.getStylesheets().add(
            Objects.requireNonNull(getClass().getResource("/cl/fitcore/css/styles.css")).toExternalForm()
        );

        primaryStage.setTitle("FitCore 24/7 — Gestión de Socios y Suscripciones");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(620);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
