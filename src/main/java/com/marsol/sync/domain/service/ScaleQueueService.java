package com.marsol.sync.domain.service;

import com.marsol.sync.application.BarCodeTransferController;
import com.marsol.sync.application.DeleteProductsController;
import com.marsol.sync.application.LabelTransfererController;
import com.marsol.sync.application.SystemParametersController;
import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.infraestructure.api.AdvertisingService;
import com.marsol.sync.infraestructure.api.LogService;
import com.marsol.sync.infraestructure.api.ScaleService;
import com.marsol.sync.infraestructure.integration.SyncDataLoader;
import com.marsol.sync.model.Log;
import com.marsol.sync.utils.ConnectionTest;
import com.marsol.sync.utils.GlobalStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

@Service
public class ScaleQueueService {

    private static final Logger logger = LoggerFactory.getLogger(ScaleQueueService.class);
    private final GlobalStore globalStore = GlobalStore.getInstance();
    private final DataTransformationService dataTransformationService;
    private final DataLoadingService dataLoadingService;
    private final LabelTransfererController labelsTransferService;
    private final ImagesTransferService imagesTransferService;
    private final ScaleService scaleService;
    private final DeleteProductsController deleteProductsController;
    private final LogService logService;
    private final AdvertisingService advertisingService;
    private final BarCodeTransferController barCodeTransferController;
    private final SystemParametersController systemParametersController;

    private final SyncDataLoader syncDataLoader;

    @Autowired
    public ScaleQueueService(DataTransformationService dataTransformationService,
                             DataLoadingService dataLoadingService,
                             LabelTransfererController labelTransfererController,
                             ImagesTransferService imagesTransferService,
                             ScaleService scaleService,
                             DeleteProductsController deleteProductsController,
                             LogService logService, AdvertisingService advertisingService,
                             BarCodeTransferController barCodeTransferController,
                             SystemParametersController systemParametersController,
                             SyncDataLoader syncDataLoader
    ) {
        this.dataTransformationService = dataTransformationService;
        this.dataLoadingService = dataLoadingService;
        this.labelsTransferService = labelTransfererController;
        this.imagesTransferService = imagesTransferService;
        this.scaleService = scaleService;
        this.deleteProductsController = deleteProductsController;
        this.logService = logService;
        this.advertisingService = advertisingService;
        this.barCodeTransferController = barCodeTransferController;
        this.systemParametersController = systemParametersController;
        this.syncDataLoader = syncDataLoader;
    }

    /**
     * Añade una balanza a una cola de prioridad si no existe
     */
    public void addScaleToPriorityQueue(Scale scale) {
        try{
            int scaleId = scale.getId();
            LocalDateTime lastUpdate = scale.getLastUpdateDateTime();
            Map<Integer, LocalDateTime> scaleMap = globalStore.getPriorityMap();
            Queue<Scale> priorityQueue = globalStore.getPriorityQueue();

            if(!scaleMap.containsKey(scaleId) || !scaleMap.get(scaleId).equals(lastUpdate)) {
                if(!ConnectionTest.sendPingRequest(scale.getiP_Balanza())){
                    Log log = new Log(0,scale.getStore(),scale.getDepartamento(),"Procesando balanza",
                            0,scale.getiP_Balanza(),scale.getLastUpdate(),"Failure");
                    log.setStatus("0");
                    logService.createLog(log);
                    logService.updateStatus(log);
                    throw new RuntimeException("Error de conexión con la balanza -> "+scale.getiP_Balanza());
                }
                priorityQueue.add(scale);
                scaleMap.put(scaleId, lastUpdate);
                logger.info("Balanza {} añadida a cola de prioridad",scale.getiP_Balanza());
            }else {
                logger.info("Balanza {} ya existe en cola de prioridad",scale.getiP_Balanza());
            }
        }catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    /**
     * Añade una balanza a la cola de actualización forzada si aún no está presente.
     */
    public void addScaleToForcedUpdateQueue(Scale scale) {
        try{
            int scaleId = scale.getId();
            Set<Integer> scaleSet = globalStore.getForcedSet();
            Queue<Scale> forcedQueue = globalStore.getForcedScalesQueue();

            if(!scaleSet.contains(scaleId)) {
                if(!ConnectionTest.sendPingRequest(scale.getiP_Balanza())){
                    Log log = new Log(0,scale.getStore(),scale.getDepartamento(),"Procesando balanza",
                            0,scale.getiP_Balanza(),scale.getLastUpdate(),"Failure");
                    log.setStatus("0");
                    logService.createLog(log);
                    logService.updateStatus(log);
                    throw new RuntimeException("Error de conexión con la balanza -> "+scale.getiP_Balanza());
                }
                forcedQueue.add(scale);
                scaleSet.add(scaleId);
                logger.info("Balanza {} añadida a la cola de carga forzada.",scale.getiP_Balanza());
            }else{
                logger.info("Balanza {} ya está en cola de carga forzada.",scale.getiP_Balanza());
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    /**
     * Procesa las Balanzas en la cola de prioridad y elimina las referencias del mapa.
     */
    public void processPriorityQueue() throws Exception {
        Queue<Scale> priorityQueue = globalStore.getPriorityQueue();
        Map<Integer, LocalDateTime> scaleMap = globalStore.getPriorityMap();

        while(!priorityQueue.isEmpty()) {
            Scale scale = priorityQueue.poll();

            //si no es dual!
            if(!scale.isEsDual()){
                if(scale != null) {
                    logger.info("Procesando balanza: {}", scale.getiP_Balanza());
                    if(!ConnectionTest.sendPingRequest(scale.getiP_Balanza())){
                        scaleMap.remove(scale.getId());
                        throw new RuntimeException("Error de conexión con la balanza -> "+scale.getiP_Balanza());
                    }
                    //Logica de procesamiento de la balanza...

                    //Eliminación de productos obsoletos
                    deleteProductsController.deleteProducts(scale);

                    //Creacion de los archivos a cargar; pienso que deben ir arriba estos!
                    //Debemos verificar, si la api nos entrega menos del 80% de los productos
                    //Cargados previamente no realizamos la carga, y mantenemos los productos anteiores
                    //La idea es basicamente que siga con los datos anteriores; osea no forzara  que se
                    //Guarden los nuevos plu.....

                    dataTransformationService.transformDataNotes(scale);
                    dataTransformationService.transformDataPLUs(scale);

                    dataLoadingService.loadNotes(scale);
                    dataLoadingService.loadPlu(scale);

                    //carga de publicidades!
                    advertisingService.cargaPublicidad(scale);

                    //Eliminar del mapa de duplicados
                    scaleMap.remove(scale.getId());
                    logger.debug("Balanza {} eliminada del mapa de control de duplicados.",scale.getiP_Balanza());
                }

            }

            //si es dual
            else{
                if(scale != null) {
                    logger.info("Procesando balanza: {}", scale.getiP_Balanza());
                    if(!ConnectionTest.sendPingRequest(scale.getiP_Balanza())){
                        scaleMap.remove(scale.getId());
                        throw new RuntimeException("Error de conexión con la balanza -> "+scale.getiP_Balanza());
                    }

                    //Logica de procesamiento de la balanza...

                    List<Scale> scaless = scaleService.getScalesByIP(scale.getiP_Balanza());

                    for (Scale s : scaless){
                        //Eliminación de productos obsoletos
                        dataTransformationService.transformDataNotes(s);
                        dataTransformationService.transformDataPLUs(s);
                    }

                    for (Scale s : scaless) {
                        // Accede a los atributos de cada Scale
                        dataLoadingService.loadNotes(s);
                        dataLoadingService.loadPlu(s);
                    }
                    deleteProductsController.deleteProductsDual(scaless);

                    //carga de publicidades!
                    advertisingService.cargaPublicidad(scale);

                    //Eliminar del mapa de duplicados
                    scaleMap.remove(scale.getId());
                    logger.debug("Balanza {} eliminada del mapa de control de duplicados.",scale.getiP_Balanza());
                }
            }

        }
    }

    /**
     * Procesa las Balanzas en la cola de actualización forzada y elimina referencias del set.
     */
    public void processForcedUpdateQueue(){
        Queue<Scale> forcedQueue = globalStore.getForcedScalesQueue();
        Set<Integer> scaleSet = globalStore.getForcedSet();

        while(!forcedQueue.isEmpty()) {
            Scale scale = forcedQueue.poll();
            if(scale != null) {
                try{
                    logger.info("Procesando balanza con carga forzada: {}", scale.getiP_Balanza());
                    if(!ConnectionTest.sendPingRequest(scale.getiP_Balanza())){
                        scaleSet.remove(scale.getId());
                        throw new RuntimeException("Error de conexión con la balanza -> "+scale.getiP_Balanza());
                    }

                    //Si no es una balanza dual
                    if(!scale.isEsDual()){

                        //Logica de procesamiento de la balanza forzada...

                        dataTransformationService.transformDataNotes(scale);
                        dataTransformationService.transformDataPLUs(scale);

                        //Cargar imágenes

                        if(scale.isEsAutoservicio()){
                            if(scale.isCargaMaestra() || scale.isCargaLayout()){
                                deleteProductsController.deleteAll(scale);
                                imagesTransferService.cargarLayout(scale);
                                scaleService.updateCargaLayout(scale);
                            }
                        }

                        //Carga PLU y Notas

                        dataLoadingService.loadNotes(scale);
                        dataLoadingService.loadPlu(scale);

                        //Este borrado compara plu balanza y server...
                        deleteProductsController.deleteProducts(scale);

                        barCodeTransferController.loadAdvancedCode(scale.getiP_Balanza());

                        systemParametersController.loadSystemParameters(scale);

                        //Carga de etiquetas
                        labelsTransferService.loadLabels(scale);

                        //Carga de publicidades
                        advertisingService.cargaPublicidad(scale);

                        //Cambio a false del parametro carga maestra
                        scaleService.updateCargaMaestra(scale);

                        //Eliminar del set de duplicados
                        scaleSet.remove(scale.getId());
                    }

                    //si es dual
                    else {
                        // CASO EN EL QUE SEA UNA BALANZA DUAL
                        List<Scale> scales = scaleService.getScalesByIP(scale.getiP_Balanza());

                        for(Scale s : scales){
                            dataTransformationService.transformDataNotes(s);
                            dataTransformationService.transformDataPLUs(s);
                        }

                        for (Scale s : scales) {
                            if(s.isEsAutoservicio()){
                                if(s.isCargaMaestra() || s.isCargaLayout()){
                                    deleteProductsController.deleteDpto(s,s.getDepartamento());
                                    imagesTransferService.cargarLayout(s);
                                }
                            }
                        }
                        scaleService.updateCargaLayout(scale);

                        //Carga PLU y Notas

                        for (Scale s : scales) {
                            // Accede a los atributos de cada Scale
                            dataLoadingService.loadNotes(s);
                            dataLoadingService.loadPlu(s);
                        }
                        deleteProductsController.deleteProductsDual(scales);

                        labelsTransferService.loadLabels(scale);

                        barCodeTransferController.loadAdvancedCode(scale.getiP_Balanza());

                        systemParametersController.loadSystemParameters(scale);

                        advertisingService.cargaPublicidad(scale);

                        scaleService.updateCargaMaestra(scale);
                        scaleSet.remove(scale.getId());
                    }


                    logger.debug("Balanza {} eliminada del set de control de duplicados.",scale.getiP_Balanza());
                } catch (RuntimeException | IOException e) {
                    logger.error("Error durante el proceso de actualización forzada de balanza {}",
                            scale.getiP_Balanza(), e);
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }


            }
        }
    }
}
