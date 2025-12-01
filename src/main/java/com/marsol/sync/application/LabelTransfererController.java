package com.marsol.sync.application;

import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.domain.service.LabelsTransferService;
import com.marsol.sync.infraestructure.api.ScaleService;
import com.marsol.sync.infraestructure.integration.SyncDataLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Collections;
import java.util.List;

@Service
public class LabelTransfererController {

    @Value("${label.path}")
    private String label_path;

    Logger logger = LoggerFactory.getLogger(LabelTransfererController.class);

    private final LabelsTransferService labelsTransferService;
    private SyncDataLoader syncDataLoader;


    @Autowired
    public LabelTransfererController(LabelsTransferService labelsTransferService) {
        this.labelsTransferService = labelsTransferService;


    }

    public void loadLabels(Scale scale) {
        try {

            String modelo = scale.getModelo();

            // Seguridad: evitar null o vacíos
            if (modelo == null || modelo.trim().isEmpty()) {
                logger.warn("El modelo de la balanza IP {} vino null o vacío. Usando fallback C-L1SMART.",
                        scale.getiP_Balanza());
                modelo = "";  // para no romper startsWith
            }

            String modeloCorto;

            // Reglas ordenadas
            if (modelo.startsWith("C-L9AI")) {
                modeloCorto = "C-L9AI";
            } else if (modelo.startsWith("C-L9")) {
                modeloCorto = "C-L9";
            } else if (modelo.startsWith("C-L1")) {
                modeloCorto = "C-L1";
            } else {
                modeloCorto = "C-L1SMART";  // fallback seguro
                logger.warn("Modelo '{}' desconocido para balanza IP {}. Usando fallback {}.",
                        modelo, scale.getiP_Balanza(), modeloCorto);
            }

            String directory = label_path
                    + modeloCorto
                    + File.separator
                    + scale.getFormato()
                    + File.separator;

            List<String> labelsTransferFiles = labelsTransferService.getLabelsFiles(directory);
            logger.info("LabelsFiles: {}", labelsTransferFiles);
            logger.info("Cargando etiquetas balanza IP: {}", scale.getiP_Balanza());

            int contador = 1;
            for (String label : labelsTransferFiles) {
                logger.info("Cargando etiqueta número: {} para balanza IP: {}", contador, scale.getiP_Balanza());
                syncDataLoader = new SyncDataLoader();

                syncDataLoader.loadFormatLabel(label, scale.getiP_Balanza(), 111);
                syncDataLoader.loadBackgroundLabel(label, scale.getiP_Balanza(), 111);
                syncDataLoader.loadFileLabel(label, scale.getiP_Balanza(), 111);

                contador++;
            }

            logger.info("Etiquetas procesadas para balanza IP: {}", scale.getiP_Balanza());

        } catch (Exception e) {
            logger.error("Error cargando etiquetas para balanza IP {}: {}",
                    scale.getiP_Balanza(), e.getMessage(), e);

            throw new RuntimeException(e);
        }
    }


//    public void loadLabels(Scale scale){
//        try{
//            String directory = label_path + scale.getFormato() + File.separator;
//
//            List<String> labelsTransferFiles = labelsTransferService.getLabelsFiles(directory);
//            logger.info("LabelsFiles: {}", labelsTransferFiles);
//            logger.info("Cargando etiquetas balanza Ip: {}", scale.getiP_Balanza());
//            int contador = 1;
//            for(String label : labelsTransferFiles){
//                logger.info("Cargando etiquetas numero: {} para balanza Ip: {}",contador, scale.getiP_Balanza());
//                syncDataLoader = new SyncDataLoader();
//
//                syncDataLoader.loadFormatLabel(label,scale.getiP_Balanza(),111);
//                syncDataLoader.loadBackgroundLabel(label, scale.getiP_Balanza(), 111);
//                syncDataLoader.loadFileLabel(label,scale.getiP_Balanza(),111);
//                contador++;
//            }
//            logger.info("Etiquetas procesadas para balanza Ip: {}", scale.getiP_Balanza());
//
//
//        } catch (RuntimeException e) {
//            throw new RuntimeException(e);
//        }
//    }


}
