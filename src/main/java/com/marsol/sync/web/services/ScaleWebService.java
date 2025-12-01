package com.marsol.sync.web.services;

import com.marsol.sync.application.DeleteProductsController;
import com.marsol.sync.application.LabelTransfererController;
import com.marsol.sync.application.SystemParametersController;
import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.domain.service.DataLoadingService;
import com.marsol.sync.domain.service.DataTransformationService;
import com.marsol.sync.domain.service.ImagesTransferService;
import com.marsol.sync.domain.service.LabelsTransferService;
import com.marsol.sync.infraestructure.api.AutoservicioApiService;
import com.marsol.sync.infraestructure.api.ScaleService;
import com.marsol.sync.infraestructure.integration.SyncDataDownloader;
import com.marsol.sync.infraestructure.integration.SyncDataLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScaleWebService {

    private final ScaleService scaleService;
    private final LabelTransfererController labelTransfererController;
    private final SyncDataDownloader syncDataDownloader;
    private final SyncDataLoader syncDataLoader;
    private final ImagesTransferService imagesTransferService;
    private final SystemParametersController systemParametersController;
    private final DeleteProductsController deleteProductsController;
    private final DataTransformationService dataTransformationService;
    private final DataLoadingService dataLoadingService;
    private final AutoservicioApiService autoservicioApiService;



    public ScaleWebService(ScaleService scaleService, LabelsTransferService labelsTransferService, LabelTransfererController labelTransfererController, SyncDataDownloader syncDataDownloader, SyncDataLoader syncDataLoader, ImagesTransferService imagesTransferService, SystemParametersController systemParametersController, DeleteProductsController deleteProductsController, DataTransformationService dataTransformationService, DataLoadingService dataLoadingService, AutoservicioApiService autoservicioApiService) {
        this.scaleService = scaleService;
        this.labelTransfererController = labelTransfererController;
        this.syncDataDownloader = syncDataDownloader;
        this.syncDataLoader = syncDataLoader;
        this.imagesTransferService = imagesTransferService;
        this.systemParametersController = systemParametersController;
        this.deleteProductsController = deleteProductsController;
        this.dataTransformationService = dataTransformationService;
        this.dataLoadingService = dataLoadingService;
        this.autoservicioApiService = autoservicioApiService;
    }

    public String obtenerMensaje() {
        // Aquí podría haber lógica, cálculos, llamadas externas, etc.
        return "¡Mensaje dinámico generado por el servicio!";
    }

    public String obtenerBalanzas(String marca){
        String balanzas = scaleService.getScalesByMarca(marca);
        return balanzas;

    }


    //IP SOURCE ES DESDE DONDE QUIERO COPIAR, DESDE QUE BALANZA!
    //IP DST ES LA BALANZA A LA CUAL QUIERO COPIARLEA DATA!
    public Boolean procesarIp(String ipSource,
                              String ipDst,
                              String etiquetas,
                              String codigos,
                              String imagenes,
                              String plu,
                              Integer store,
                              Integer depto,
                              String sysparameters,
                              Boolean esAutoservicio) throws IOException {

        if (ipSource == null || ipDst == null) {
            System.out.println("IP de origen o destino no puede ser null");
            return false;
        }

        //Si está pinchado la opcion etiquetas / labels
        //para la carga de etiquetasa, hay que tener los 16 formatos; como siempre son los mismos prefiero rescatarlos del servidor
        //que esta descargando de cada balanzas la mismas etiquetas; osea no tiene sentido, asi que ira al servidor a rescatar las etiquetas

        //OK
            if (etiquetas != null) {
            // Procesar etiquetas
            List<Scale> scales = scaleService.getScalesByIP(ipDst);
            Scale scale = scales.isEmpty() ? null : scales.get(0);


                labelTransfererController.loadLabels(scale);
        }

        //CODIGOS DE BARRA AVANZADOS
        //OBTENGO LOS CODIGOS DE BARRA DE UNA BALANZA
        //OK
        //ESTA FUNCIOANNDO AVECES NUEVAMENTE.!!!
        if (codigos != null) {
            Path tempFile = null;

            try {
                tempFile = Files.createTempFile("advancedcode", ".txt");

                // Descargar en el archivo
                syncDataDownloader.downloadAdvancedBarcodes(tempFile.toString(), ipSource);

                // Cargar desde el mismo archivo
                syncDataLoader.loadAdvancedBarcodes(tempFile.toString(), ipDst);

            } catch (IOException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Buenas prácticas: restaurar el estado de interrupción
                System.err.println("Operación interrumpida: " + e.getMessage());
            } finally {
                if (tempFile != null) {
                    try {
                        Files.deleteIfExists(tempFile);
                        System.out.println("Archivo temporal eliminado: " + tempFile);
                    } catch (IOException e) {
                        System.err.println("Error al eliminar archivo temporal: " + e.getMessage());
                    }
                }
            }
        }

        //DEBO COMPROBAR ESTO EN EL LAB
        if (imagenes != null) {
            // Procesar imágenes
            // MISMA LOGICA ANTERIOR, IRÁ A BUSCAR LAS IMAGENES AL SERVIDOR YA QUE ACCEDER A UN EQUIPO Y SACAR LA DATA..
//            Scale scaleTemp = new Scale();
//            scaleTemp.setiP_Balanza(ipDst);
//            scaleTemp.setDepartamento(depto);
//            scaleTemp.setStore(store);
//            scaleTemp.setEsAutoservicio(esAutoservicio);
            Scale scaleTemp = scaleService.getScalesByIP(ipDst).get(0);
            imagesTransferService.cargarLayout(scaleTemp);
            //necesito tienda, departamento e ip

        }

        //OK
        if (plu != null) {

            Path tempFile = null;
            Path tempFileNote1 = null;
            Path tempFileNote2 = null;
            Path tempFileNote3 = null;
            Path tempFileNote4 = null;

            try {
                tempFile = Files.createTempFile("pluTemp", ".txt");
                tempFileNote1 = Files.createTempFile("noteTemp1", ".txt");
                tempFileNote2 = Files.createTempFile("noteTemp2", ".txt");
                tempFileNote3 = Files.createTempFile("noteTemp3", ".txt");
                tempFileNote4 = Files.createTempFile("noteTemp4", ".txt");

                // 🔽 Usas los archivos
                syncDataDownloader.downloadPLU(tempFile.toString(), ipSource);

                // BORRAMOS EL DEPARTAMENTO ANTERIOR, YA QUE NO LO QUIERO
                Scale scaleTemp = scaleService.getScalesByIP(ipDst).get(0);
                deleteProductsController.deleteDpto(scaleTemp,depto);

                syncDataLoader.loadPLU(tempFile.toString(), ipDst);

                syncDataDownloader.downloadNote(1, tempFileNote1.toString(), ipSource);
                syncDataDownloader.downloadNote(2, tempFileNote2.toString(), ipSource);
                syncDataDownloader.downloadNote(3, tempFileNote3.toString(), ipSource);
                syncDataDownloader.downloadNote(4, tempFileNote4.toString(), ipSource);

                syncDataLoader.loadNotes(tempFileNote1.toString(), ipDst, 1);
                syncDataLoader.loadNotes(tempFileNote2.toString(), ipDst, 2);
                syncDataLoader.loadNotes(tempFileNote3.toString(), ipDst, 3);
                syncDataLoader.loadNotes(tempFileNote4.toString(), ipDst, 4);

            } finally {
                // 🔽 Intentar borrar todos los archivos
                try { if (tempFile != null) Files.deleteIfExists(tempFile); } catch (Exception ignored) {}
                try { if (tempFileNote1 != null) Files.deleteIfExists(tempFileNote1); } catch (Exception ignored) {}
                try { if (tempFileNote2 != null) Files.deleteIfExists(tempFileNote2); } catch (Exception ignored) {}
                try { if (tempFileNote3 != null) Files.deleteIfExists(tempFileNote3); } catch (Exception ignored) {}
                try { if (tempFileNote4 != null) Files.deleteIfExists(tempFileNote4); } catch (Exception ignored) {}
            }

        }

        if (sysparameters != null) {
            List<Scale> scales = scaleService.getScalesByIP(ipDst);

            if (scales.isEmpty()) {
                // Manejo del caso sin resultados (log, warning, etc.)
                System.out.println("No se encontró ninguna balanza para la IP: " + ipDst);
            }
            else {
                Scale scale = scales.get(0);
                systemParametersController.loadSystemParameters(scale);
            }
        }


        return true;
    }

    private final String dbPath = "/usr/lib/balance-app/.dart_tool/app.db"; // ⚠️ cambia a la ruta real de tu SQLite

    public boolean guardarUsuario(String ipBalanza, String usuario, String password, int rolInd) {
        String url = "jdbc:sqlite:/usr/lib/balance-app/.dart_tool/app.db";

        String sql = """
        INSERT INTO OperatorTbl (ID, Password, Name, AuthorID, Permission, Islogin, loginTime)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT(ID) DO UPDATE SET
            Password = excluded.Password,
            Name = excluded.Name,
            AuthorID = excluded.AuthorID,
            Permission = excluded.Permission,
            Islogin = excluded.Islogin,
            loginTime = excluded.loginTime;
        """;

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int id = Integer.parseInt(usuario);  // Usamos "usuario" como ID numérico

            ps.setInt(1, id);                   // ID
            ps.setString(2, password);          // Password
            ps.setString(3, usuario);           // Name (puedes cambiarlo)
            ps.setString(4, "Marsol");          // AuthorID fijo
            ps.setInt(5, rolInd);               // Permission
            ps.setInt(6, 0);                    // Islogin (0 = no logueado)
            ps.setLong(7, System.currentTimeMillis() / 1000); // loginTime (timestamp en segundos)

            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    // 👉 Versión para ejecutar un archivo SQL completo
    public boolean ejecutarScript(Path scriptPath) {
        String url = "jdbc:sqlite:" + dbPath;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {

            String script = Files.readString(scriptPath);
            for (String query : script.split(";")) {
                if (!query.trim().isEmpty()) {
                    stmt.execute(query.trim());
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    //Cargar excel

    public boolean cargaMasiva(Scale scale){

        try{

            //autoservicioApiService.createScale(scale);
            scaleService.createScale(scale);
            return true;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

}
