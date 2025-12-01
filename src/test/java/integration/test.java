package integration;

import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.domain.service.LabelsTransferService;
import com.marsol.sync.infraestructure.adapter.SyncManager;
import com.marsol.sync.infraestructure.adapter.SyncSDKIntf;
import com.marsol.sync.infraestructure.api.ApiService;
import com.marsol.sync.infraestructure.api.AuthService;
import com.marsol.sync.infraestructure.integration.SyncDataDownloader;
import com.marsol.sync.infraestructure.integration.SyncDataLoader;
import com.sun.jna.NativeLibrary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;


public class test {

    @Value("${label.path}")
    private String labeldirectory;

    private SyncDataDownloader syncDataDownloader = new SyncDataDownloader();


    @Test
    public void test2() throws IOException {

        syncDataDownloader.downloadAdvancedBarcodes("C:\\Users\\sistemas\\Desktop\\prueba\\fiambreria\\advancedcode.txt","10.107.127.120");
    }

    @Test
    public void test3() throws IOException, InterruptedException {

        String archivo = "C:\\Users\\Balanzas\\Desktop\\prueba\\advancedCode.txt";
        String ip = "10.105.197.19";
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        syncDataLoader.loadAdvancedBarcodes(archivo,ip);
    }

    @Test
    public void test4() throws IOException, InterruptedException {

        SyncDataLoader syncDataLoader = new SyncDataLoader();
        syncDataLoader.loadSystemParameters("C:\\Users\\Balanzas\\Desktop\\DefaultParameters.txt","192.168.100.254",111);

    }
    @Test
    public void test44() throws IOException, InterruptedException {

        String archivo = "C:\\Users\\Balanzas\\Desktop\\asd.txt";
        String ip = "10.145.135.147";
        SyncDataDownloader syncDataDownloader = new SyncDataDownloader();
        syncDataDownloader.downloadSystemParameters(archivo,ip);
    }

    @Test
    public void test5() throws IOException, InterruptedException {

                syncDataDownloader.downloadLabel("C:\\Users\\sistemas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto Walmart\\Default Configuration Balance\\test4.lbl","192.168.2.239");
    }

    @Test
    public void test6() throws IOException, InterruptedException {
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        String path = "C:\\Users\\Balanzas\\Desktop\\prueba\\ParametrosSDKPassowrd.txt";
        syncDataLoader.loadSystemParameters(path, "10.98.33.137", 111);

        //ESTO FUNCIONA PERO NO ME DESCARGA LOS MISMO PARAMETROS QUE EL SYNC TOOL
        //syncDataDownloader.downloadSystemParameters("C:\\Users\\sistemas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto Walmart\\Default Configuration Balance\\AvanceWalmart-18072025.txt", "192.168.2.239");


    }

    @Test
    public void test7() throws IOException, InterruptedException {

        syncDataDownloader.downloadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\test.txt","192.168.2.239");
    }

    @Test
    public void test8() throws IOException, InterruptedException {

        for(int i=1;i<=4;i++){
            syncDataDownloader.downloadNote(i,"C:\\Users\\sistemas\\Desktop\\prueba\\note"+i+".txt","192.168.2.239");
        }
    }

    @Test
    public void test9() throws IOException, InterruptedException{
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        for(int i=1;i<=4;i++){
            syncDataLoader.loadNotes("C:\\Users\\sistemas\\Desktop\\prueba\\note"+i+".txt","10.134.106.137",i);
        }
    }


    @Test
    public void test10() throws IOException, InterruptedException {
        syncDataDownloader.downloadAdvertisement("C:\\Users\\sistemas\\Desktop\\prueba\\publicidad.txt","192.168.2.239");
        //syncDataDownloader.downloadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\PLU.txt","192.168.2.239");
    }


    @Test
    public void test11() throws IOException, InterruptedException {

        String archivo = "C:\\Users\\sistemas\\Desktop\\prueba\\advancedCode.txt";
        String ip = "10.134.106.137";
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        syncDataLoader.loadAdvancedBarcodes(archivo,ip);
    }

    @Test
    public void test12() throws IOException, InterruptedException {

        String archivo = "C:\\Users\\sistemas\\Desktop\\prueba\\advancedCode.txt";
        String ip = "10.105.197.19";
        syncDataDownloader.downloadAdvancedBarcodes(archivo,ip);

    }

    //poubluicad



    //products

    @Test
    public void test13() throws IOException, InterruptedException {



        //syncDataDownloader.downloadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\verdureria\\plu.txt","10.107.127.120");
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        syncDataLoader.loadPLU("C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\pendings\\PLU_72_94.txt","10.145.135.147");

    }


    //downlaod and load plu
    @Test
    public void test14() throws IOException, InterruptedException {



        //syncDataDownloader.downloadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\verdureria\\plu.txt","192.168.2.239");
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        syncDataLoader.loadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\verdureria\\plu.txt","192.168.2.239");

    }



    //LOAD BALANCE FROM ZERO


    @Test
    public void test15() throws IOException, InterruptedException{
        SyncDataDownloader syncDataDownloader = new SyncDataDownloader();
        //Path tempFile = Files.createTempFile("tempFilePlu", ".txt");

        // Muestra la ruta del archivo temporal
        //System.out.println("Archivo temporal creado en: " + tempFile.toString());

        syncDataDownloader.downloadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\xde.txt","192.168.2.239");
    }

    @Test
    public void test16() throws IOException, InterruptedException{
        SyncDataLoader syncDataLoader = new SyncDataLoader();
        syncDataLoader.loadPLU("C:\\Users\\sistemas\\Desktop\\prueba\\xde.txt", "192.168.2.239");
    }

    @Test
    public void test17() throws IOException, InterruptedException{

        syncDataDownloader.downloadAdvancedBarcodes("C:\\Users\\sistemas\\Desktop\\prueba\\advancedcodetestnewsdk.txt", "192.168.2.239");
    }

    @Test
    public void test18() throws IOException, InterruptedException{

        syncDataDownloader.downloadNote(1,"C:\\Users\\sistemas\\Desktop\\prueba\\note1.txt", "192.168.2.239");
        syncDataDownloader.downloadNote(2,"C:\\Users\\sistemas\\Desktop\\prueba\\note1.txt", "192.168.2.239");
        syncDataDownloader.downloadNote(3,"C:\\Users\\sistemas\\Desktop\\prueba\\note1.txt", "192.168.2.239");
        syncDataDownloader.downloadNote(4,"C:\\Users\\sistemas\\Desktop\\prueba\\note1.txt", "192.168.2.239");

    }


    @Test
    public void test19(){

        LabelsTransferService labelsTransferService = new LabelsTransferService();
        List<String> labelsTransferFiles = labelsTransferService.getLabelsFiles("C:\\Users\\sistemas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto Walmart\\Etiquetas\\Etiquetas Completas 24_06_2025");
        System.out.println(labelsTransferFiles);

    }


    @Test
    public void testPLUDownload(){
        try{
            syncDataDownloader.downloadPLU("C:\\Users\\sistemas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto Walmart\\DeleteDirectory\\pluDelete_72_94_.txt","10.105.197.19");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Test
    public void testLabelUpload(){
        try{
            SyncDataLoader syncDataLoader = new SyncDataLoader();
            LabelsTransferService labelsTransferService = new LabelsTransferService();
            List<String> labelsTransferFiles =  labelsTransferService.getLabelsFiles("C:\\Users\\Balanzas\\Desktop\\SupermercadosNuevo\\Supermercados\\C-L9AI\\C M");
            String Ip = "10.145.135.147";
            for(String label : labelsTransferFiles){
                syncDataLoader = new SyncDataLoader();
                syncDataLoader.loadFormatLabel(label,Ip,111);
                syncDataLoader.loadBackgroundLabel(label, Ip, 111);
                syncDataLoader.loadFileLabel(label,Ip,111);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }



    @Test
    public void puedeserpa() throws IOException, InterruptedException {
        // Inicializar SDK para este test
        SyncSDKIntf sync = SyncManager.getInstance();
        sync.SDK_Initialize();

        try {
            SyncDataLoader syncDataLoader = new SyncDataLoader();
            syncDataLoader.loadAdvancedBarcodes(
                    "C:\\Users\\Balanzas\\Desktop\\prueba\\advancedCode.txt",
                    "192.168.100.214"
            );
        } finally {
            // Finalizar SDK para liberar recursos
            sync.SDK_Finalize();
        }
    }

    @Test
    public void puedeserpa2() throws IOException, InterruptedException {
        // Inicializar SDK para este test
        SyncSDKIntf sync = SyncManager.getInstance();
        sync.SDK_Initialize();

        try {
            syncDataDownloader.downloadSystemParameters(
                    "C:\\Users\\Balanzas\\Desktop\\jajajaja.txt",
                    "10.58.135.137"
            );
        } finally {
            // Finalizar SDK para liberar recursos
            sync.SDK_Finalize();
        }
    }


    @Test
    public void loadAllDataToScale() throws IOException, InterruptedException {
        // Inicializar SDK
        SyncSDKIntf sync = SyncManager.getInstance();
        sync.SDK_Initialize();

        String ip = "10.58.135.137";

        try {
            SyncDataLoader loader = new SyncDataLoader();
//            LabelsTransferService labelsService = new LabelsTransferService();



            // 1️⃣ Cargar PLU
//            loader.loadPLU(
//                    "C:\\Users\\Balanzas\\Desktop\\prueba\\plupuedeserpa.txt",
//                    ip
//            );

//            // 2️⃣ Cargar etiquetas (formato, fondo y archivo)
//            List<String> labelFiles = labelsService.getLabelsFiles(
//                    "C:\\Users\\Balanzas\\Desktop\\labels"
//            );
//            for (String label : labelFiles) {
//                loader.loadFormatLabel(label, ip, 111);
//                loader.loadBackgroundLabel(label, ip, 111);
//                loader.loadFileLabel(label, ip, 111);
//            }

//            // 3️⃣ Cargar parámetros del sistema
//            loader.loadSystemParameters(
//                    "C:\\Users\\Balanzas\\Desktop\\prueba\\ParametrosSDK.txt",
//                    ip,
//                    111
//            );



            // 4️⃣ Cargar códigos de barra avanzados
            loader.loadAdvancedBarcodes(
                    "C:\\Users\\Balanzas\\Desktop\\prueba\\advancedcodetestnewsdk.txt",
                    ip
            );

            System.out.println("✅ Todos los datos fueron cargados a la balanza en " + ip);

        } finally {
            // Finalizar SDK
            sync.SDK_Finalize();
        }
    }


    @Test
    public void downloadAllDataFromScale() throws IOException, InterruptedException {
        // Inicializar SDK
        SyncSDKIntf sync = SyncManager.getInstance();
        sync.SDK_Initialize();

        String ip = "10.105.197.16";

        try {
            SyncDataDownloader downloader = new SyncDataDownloader();
            LabelsTransferService labelsService = new LabelsTransferService();

            // 1️⃣ Descargar códigos de barra avanzados
//            downloader.downloadAdvancedBarcodes(
//                    "C:\\Users\\Balanzas\\Desktop\\prueba\\advancedcodetestnewsdk_download.txt",
//                    ip
//            );

            // 2️⃣ Descargar PLU
            downloader.downloadPLU(
                    "C:\\Users\\Balanzas\\Desktop\\plupuedeserpa_download.txt",
                    ip
            );

//            // 3️⃣ Descargar etiquetas (no se descargan las balanzas, solo simular)
//            List<String> labelFiles = labelsService.getLabelsFiles(
//                    "C:\\Users\\Balanzas\\Desktop\\labels"
//            );
//            for (String label : labelFiles) {
//                // Solo se podrían descargar si tuvieras la ruta destino, aquí se simula
//                System.out.println("Simulando descarga de etiqueta: " + label);
//            }
//
//            // 4️⃣ Descargar parámetros del sistema
//            downloader.downloadSystemParameters(
//                    "C:\\Users\\Balanzas\\Desktop\\prueba\\ParametrosSDK_download.txt",
//                    ip
//            );

            System.out.println("✅ Todos los datos fueron descargados desde la balanza en " + ip);
        } finally {
            // Finalizar SDK
            sync.SDK_Finalize();
        }
    }

    @Test
    public void loadAllDataToScaleSafely() throws IOException, InterruptedException {
        String ip = "10.145.135.147";

        // 🔹 Inicializar el SDK solo una vez
        SyncSDKIntf sync = SyncManager.getInstance();
        sync.SDK_Initialize();
        try {
            // 🔹 Bloque 1: Advanced Barcodes
            SyncDataLoader loader = new SyncDataLoader();

            // 🔹 Bloque 2: PLU, etiquetas y parámetros del sistema
            loader = new SyncDataLoader();
            LabelsTransferService labelsService = new LabelsTransferService();

////            // 1️⃣ Cargar PLU
            loader.loadPLU("C:\\Users\\Balanzas\\Desktop\\plu_72_94.txt", ip);
            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\Note1_72_94.txt", ip, 1);
            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\Note2_72_94.txt", ip, 2);
            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\Note3_72_94.txt", ip, 3);


//            // 2️⃣ Cargar etiquetas
//            List<String> labelFiles = labelsService.getLabelsFiles("C:\\Users\\Balanzas\\Desktop\\SupermercadosNuevo\\Supermercados\\C-L9AI\\C M");
//            for (String label : labelFiles) {
//                loader.loadFormatLabel(label, ip, 111);
//                loader.loadBackgroundLabel(label, ip, 111);
//                loader.loadFileLabel(label, ip, 111);
//            }
//
//            Boolean resp = loader.loadAdvancedBarcodes(
//                    "C:\\Users\\Balanzas\\Desktop\\prueba\\advancedcodetestnewsdk.txt",
//                    ip
//            );
//            System.out.println("✅ Advanced Barcodes cargados correctamente."+ resp);
//
//            // 3️⃣ Cargar parámetros del sistema
//            loader.loadSystemParameters("C:\\Users\\Balanzas\\Desktop\\DefaultParameters.txt", ip, 111);

            System.out.println("✅ PLU, etiquetas y parámetros cargados correctamente.");
        } finally {
            // 🔹 Finalizar el SDK solo una vez
            sync.SDK_Finalize();
        }

        System.out.println("✅ Todos los datos cargados a la balanza con éxito.");
    }



    //UNIMARC
    @Test
    public void loadAllDataToScaleSafelyUNIMARC() throws IOException, InterruptedException {
        String ip = "";

////        // 🔹 Bloque 1: Advanced Barcodes
//        SyncSDKIntf sync1 = SyncManager.getInstance();
//        sync1.SDK_Initialize();
//        try {
//            SyncDataLoader loader = new SyncDataLoader();
//            loader.loadAdvancedBarcodes(
//                    "C:\\Users\\Balanzas\\Desktop\\prueba\\advancedcodetestnewsdk.txt",
//                    ip
//            );
//            System.out.println("✅ Advanced Barcodes cargados correctamente.");
//        } finally {
//            sync1.SDK_Finalize();
//        }

        // 🔹 Bloque 2: PLU, etiquetas y parámetros del sistema
        SyncSDKIntf sync2 = SyncManager.getInstance();
        sync2.SDK_Initialize();
        try {
            SyncDataLoader loader = new SyncDataLoader();
//            LabelsTransferService labelsService = new LabelsTransferService();
//
//            // 1️⃣ Cargar PLU
//            loader.loadPLU(
//                    "C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto SMU\\Productos\\PLU.txt",
//                    ip
//            );
//            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto SMU\\Productos\\N1.txt",ip,1);
//            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto SMU\\Productos\\N2.txt",ip,2);
//            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto SMU\\Productos\\N3.txt",ip,3);
//            loader.loadNotes("C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto SMU\\Productos\\N4.txt",ip,4);
//
////            // 2️⃣ Cargar etiquetas
//            List<String> labelFiles = labelsService.getLabelsFiles(
//                    "C:\\Users\\Balanzas\\Desktop\\MARSOL\\HPRT\\Balanza HPRT\\Proyecto SMU\\Productos\\labels"
//            );
//            for (String label : labelFiles) {
//                loader.loadFormatLabel(label, ip, 111);
//                loader.loadBackgroundLabel(label, ip, 111);
//                loader.loadFileLabel(label, ip, 111);
//            }

            // 3️⃣ Cargar parámetros del sistema
            loader.loadSystemParameters(
                    "C:\\Users\\Balanzas\\Desktop\\DefaultParameters.txt",
                    "10.219.226.137",
                    111
            );

            System.out.println("✅ PLU, etiquetas y parámetros cargados correctamente.");
        } finally {
            sync2.SDK_Finalize();
        }

        System.out.println("✅ Todos los datos cargados a la balanza con éxito.");
    }




    //TOKEN
    @Test
    public void getToken(){

        RestTemplate restTemplate = new RestTemplate();
        AuthService authService = new AuthService(restTemplate);
//        String token = authService.getToken("http://10.10.26.162:55001/auth/infonut","infonut_user", "123");
//        System.out.println(token);
//        String token = authService.getTokenNew("http://10.177.172.60:8000/token", "Marsol", "Walmart");
//        System.out.println(token);
    }

    //API SERVICE
    @Test
    public void getData(){

        RestTemplate restTemplate = new RestTemplate();
        AuthService authService = new AuthService(restTemplate); // depende de tu implementación
        ApiService<Object> apiService = new ApiService<>(restTemplate, authService);
        String jsonResponse =apiService.getData("http://10.10.26.162:55001/apigateway/product/72/94","http://10.10.26.162:55001/auth/infonut","infonut_user", "123" );
        System.out.println(jsonResponse);



    }

    @Test
    public void testGetDataNew() {
        RestTemplate restTemplate = new RestTemplate();
        AuthService authService = new AuthService(restTemplate);
        ApiService<Object> apiService = new ApiService<>(restTemplate, authService);

        String authEndpoint = "http://10.177.172.60:8000/token";
        String endpoint = "http://10.177.172.60:8000/Articulo/alldepto/72/94";
        String username = "Marsol";
        String password = "Walmart";

        String jsonResponse = apiService.getDataNew(endpoint, authEndpoint, username, password);
        System.out.println(jsonResponse);
    }









}
