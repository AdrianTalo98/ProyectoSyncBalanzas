package com.marsol.sync.application;

import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.domain.service.*;
import com.marsol.sync.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class DeleteProductsController {

    private static final Logger logger = LoggerFactory.getLogger(DeleteProductsController.class);

    private final DataExtractionService dataExtractionService;
    private final DeleteScaleProductService deleteScaleProductService;
    private final ProductComparisonService productComparisonService;
    private final ScaleDataReaderService scaleDataReaderService;
    private final WriteDeleteFileService writeDeleteFileService;

    @Autowired
    public DeleteProductsController(DataExtractionService dataExtractionService,
                                     DeleteScaleProductService deleteScaleProductService,
                                     ProductComparisonService productComparisonService,
                                     ScaleDataReaderService scaleDataReaderService,
                                     WriteDeleteFileService writeDeleteFileService){
        this.dataExtractionService = dataExtractionService;
        this.deleteScaleProductService = deleteScaleProductService;
        this.productComparisonService = productComparisonService;
        this.scaleDataReaderService = scaleDataReaderService;
        this.writeDeleteFileService = writeDeleteFileService;
    }

    public void deleteProducts(Scale scale){
        logger.info("Comenzando proceso de eliminación de productos balanza -> {}",scale.getiP_Balanza());
        List<Item> serverProducts = dataExtractionService.getItems(scale.getStore(),scale.getDepartamento(),scale.isEsAutoservicio());
        List<Integer> scaleProducts;
        List<Integer> productsToDelete;
        try{
            scaleProducts = scaleDataReaderService.getProductFromScale(scale);
        }catch (Exception e){
            scaleProducts = Collections.emptyList();
            logger.error("{}",e.getMessage());
        }
        try{
            productsToDelete = productComparisonService.compareProducts(serverProducts, scaleProducts,scale);
        }catch (Exception e){
            productsToDelete = Collections.emptyList();
            logger.error("{}",e.getMessage());
        }
        try{
            writeDeleteFileService.generateDeleteFile(productsToDelete,scale);
        }catch (Exception e){
            logger.error("{}",e.getMessage());
        }

        try{
            deleteScaleProductService.deleteFromScale(scale);
        }catch (Exception e){
            logger.error("{}",e.getMessage());
        }
    }



    public void deleteProductsDual(List<Scale> scales) throws Exception {
        logger.info("Comenzando proceso de eliminación balanzas Dual");

        List<Item> allItemsDptoServer = new ArrayList<>();
        List<Integer> allScaleProducts = new ArrayList<>();
        List<Integer> productsToDelete;



        for (Scale s : scales){
            List<Item> serverProducts = dataExtractionService.getItems(s.getStore(),s.getDepartamento(),s.isEsAutoservicio());
            allItemsDptoServer.addAll(serverProducts);
            List<Integer> scaleProducts = scaleDataReaderService.getProductFromScale(s);
            allScaleProducts.addAll(scaleProducts);

        }

        productsToDelete = productComparisonService.compareProducts(allItemsDptoServer, allScaleProducts,scales.get(0));

        if (productsToDelete != null && !productsToDelete.isEmpty()) {
            writeDeleteFileService.generateDeleteFile(productsToDelete, scales.get(0));
            deleteScaleProductService.deleteFromScale(scales.get(0));
            logger.info("Archivo de eliminación generado con {} productos para balanza {}",
                    productsToDelete.size(), scales.get(0).getiP_Balanza());
        } else {
            logger.info("No hay productos para eliminar en la balanza {}", scales.get(0).getiP_Balanza());
        }









    }

    public void deleteAll(Scale scale){
        logger.info("Comenzando proceso de eliminación de todos productos balanza -> {}",scale.getiP_Balanza());
        try{
            deleteScaleProductService.deleteFromScale2(scale);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }


    }

    public void deleteDpto(Scale scale, int dpto){
        logger.info("Proceso para borrar un departamento -> {}",scale.getiP_Balanza());
        try{
            deleteScaleProductService.deleteDepto(scale,dpto);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}

