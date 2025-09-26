package com.marsol.sync.domain.service;

import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.infraestructure.integration.SyncDataDownloader;
import com.marsol.sync.infraestructure.integration.SyncDataLoader;
import com.marsol.sync.utils.ConnectionTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.stream.Stream;

@Service
public class DeleteScaleProductService {
    private final static Logger logger = LoggerFactory.getLogger(DeleteScaleProductService.class);
    private final SyncDataLoader syncDataLoader;
    private final SyncDataDownloader syncDataDownloader;

    @Value("${directory.pendings}")
    private String pendings;

    @Value("${directory.delete}")
    private String directoryDelete;

    @Autowired
    public DeleteScaleProductService(SyncDataLoader syncDataLoader, SyncDataDownloader syncDataDownloader) {
        this.syncDataLoader = syncDataLoader;
        this.syncDataDownloader = syncDataDownloader;
    }

    public void deleteFromScale(Scale scale) throws Exception {
        String filename = String.join("_","pluDelete",String.valueOf(scale.getStore()),String.valueOf(scale.getDepartamento()),".txt");
        String file_path = pendings+filename;
        Path path = Paths.get(file_path);
        boolean file_exists = Files.exists(path);
        String ip = scale.getiP_Balanza();

        if(!file_exists){
            throw new FileNotFoundException("No existe el archivo: "+file_path);
        }
        long count = contarLineasSinHeader(path);

        if(ip == null || !ConnectionTest.sendPingRequest(ip)){
            throw new FileNotFoundException("IP nula o sin conexion, campo invalido");
        }

        logger.info("Se eliminaran {} productos en la balanza -> {}",count,ip);
        boolean result = syncDataLoader.deletePLU(file_path,ip);
        if(!result){
            throw new Exception("Error durante la eliminación del archivo "+file_path+" en balanza -> "+ip);
        }
        logger.info("Productos eliminados en la balanza -> {}",ip);

        try{
            Files.delete(path);
            logger.info("Archivo eliminado: {}",file_path);
        }catch(IOException e){
            throw new IOException("Error al eliminar el archivo: "+file_path);
        }
    }

    public long contarLineasSinHeader(Path path) {
        try (Stream<String> lines = Files.lines(path)) {
            return lines.skip(1).count();
        } catch (IOException | SecurityException e) {
            logger.debug("No se pudo contar las lineas del archivo: {} {}", path,e.getMessage(), e);
            return -1L;
        }
    }

    public void deleteFromScale2(Scale scale){

        String ip = scale.getiP_Balanza();

        String filename = String.join("_","pluDelete",String.valueOf(scale.getStore()),String.valueOf(scale.getDepartamento()),".txt");
        String file_path = directoryDelete+filename;

        filecreate(scale,file_path);

        try {
            File file = new File(file_path);
            if (file.createNewFile()) {
                logger.info("Se eliminaran productos en la balanza -> {}", scale.getiP_Balanza());
                boolean result = syncDataLoader.deletePLU(file_path,ip);
                if(!result){
                    throw new Exception("Error durante la eliminación del archivo "+file_path+" en balanza -> "+ip);
                }
                logger.info("Productos eliminados en la balanza ip: -> {}",ip);

            } else {
                System.out.println("El archivo ya existe.");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    public void filecreate(Scale scale, String Path){

        try{
            boolean result = syncDataLoader.createFilePLU(Path,scale.getiP_Balanza());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public void deleteDepto(Scale scale, int Dpto) {
        Path tempFile = null;
        Path outputFile = null;
        try {
            // 1. Crear archivo temporal de entrada
            tempFile = Files.createTempFile("miTemp_", ".txt");

            // 2. Descargar archivo PLU desde la balanza
            syncDataDownloader.downloadPLU(tempFile.toString(), scale.getiP_Balanza());

            // 3. Crear archivo de salida donde guardaremos solo los LFCode
            outputFile = Files.createTempFile("LFCodeDepto_", ".txt");

            // 4. Escribir la cabecera
            Files.writeString(outputFile, "LFCode\n");

            // 5. Leer línea por línea del archivo original
            try (BufferedReader br = Files.newBufferedReader(tempFile)) {
                String linea;
                boolean primera = true; // para saltar cabecera

                while ((linea = br.readLine()) != null) {
                    if (primera) {
                        primera = false;
                        continue;
                    }

                    // Dividir por tabulaciones
                    String[] campos = linea.split("\t");

                    if (campos.length > 2) {
                        int deptoArchivo = Integer.parseInt(campos[2]);

                        if (deptoArchivo == Dpto) {
                            String lfCode = campos[0]; // Columna LFCode
                            // Añadir al archivo de salida
                            Files.writeString(outputFile, lfCode + "\n", StandardOpenOption.APPEND);
                        }
                    }
                }
            }

            boolean result = syncDataLoader.deletePLU(outputFile.toString(), scale.getiP_Balanza());
            if (result) {
                logger.info("Departamento {} borrado correctamente de la balanza {}", Dpto, scale.getiP_Balanza());
            }

        } catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        } finally {
            // 6. Eliminar archivos temporales
            try {
                if (tempFile != null) {
                    Files.deleteIfExists(tempFile);
                }
                if (outputFile != null) {
                    Files.deleteIfExists(outputFile);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }



}
