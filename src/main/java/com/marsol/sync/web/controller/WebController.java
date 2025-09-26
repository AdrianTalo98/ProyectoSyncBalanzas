package com.marsol.sync.web.controller;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.marsol.sync.domain.model.Scale;
import com.marsol.sync.infraestructure.integration.SyncDataDownloader;
import com.marsol.sync.infraestructure.integration.SyncDataLoader;
import com.marsol.sync.utils.ConnectionTest;
import com.marsol.sync.web.services.ScaleWebService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
@Controller
public class WebController {


    private List<String> ips = List.of("192.168.2.239");

    private final SyncDataLoader syncDataLoader;
    private final SyncDataDownloader syncDataDownloader;
    private final ScaleWebService scaleWebService;
    public WebController(SyncDataLoader syncDataLoader, SyncDataDownloader syncDataDownloader, ScaleWebService scaleWebService) {
        this.syncDataLoader = syncDataLoader;
        this.syncDataDownloader = syncDataDownloader;
        this.scaleWebService = scaleWebService;
    }


    @GetMapping("/")
    public String index(@RequestParam(name = "marca", required = false, defaultValue = "HPRT") String marca, Model model) throws IOException {


        String balanzas = scaleWebService.obtenerBalanzas(marca);


        Type listType = new TypeToken<List<Scale>>() {}.getType();
        List<Scale> lista = new Gson().fromJson(balanzas, listType);

//        for (Scale scale : lista) {
//            if(!ConnectionTest.sendPingRequest(scale.getiP_Balanza())){
//                scale.setStatus("0");
//            }else {
//                scale.setStatus("1");
//            }
//        }


        model.addAttribute("marca", marca); // para que el input mantenga el valor
        model.addAttribute("balanzas", lista);
        model.addAttribute("cantidadBalanzas", lista.size()); // 👉 cantidad

        return "index";
    }

    @GetMapping("/ping")
    @ResponseBody
    public Map<String, Object> ping(@RequestParam("ip") String ip) {
        Map<String, Object> result = new HashMap<>();
        result.put("ip", ip);

        try {
            String os = System.getProperty("os.name").toLowerCase();
            String command = os.contains("win") ? "ping -n 1 " + ip : "ping -c 1 " + ip;

            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            boolean alive = (exitCode == 0);

            result.put("alive", alive);
        } catch (Exception e) {
            result.put("alive", false);
            result.put("error", e.getMessage());
        }

        return result;
    }



    @GetMapping("/parametros")
    public String mostrarFormularioCarga() {
        return "parametros";
    }

    @GetMapping("/probar")
    public String probarIP(@RequestParam(name = "ip") String ip, Model model) throws IOException, InterruptedException {

        // Aquí podrías hacer alguna verificación de la IP (ping, validación, etc.)
        // Por ahora simplemente se pasa al modelo

        Path tempFile = Files.createTempFile(null, ".txt");
// Escribe en el archivo
        syncDataDownloader.downloadAdvancedBarcodes(tempFile.toString(), ip);
// Luego léelo
        syncDataLoader.loadAdvancedBarcodes(tempFile.toString(), ip);
// Si quieres, elimínalo manualmente después
        Files.deleteIfExists(tempFile);



        model.addAttribute("ipProbar", ip);
        model.addAttribute("resultado", "Conexión exitosa"); // Puedes cambiar esto con lógica real

        return "resultadoProbar"; // Thymeleaf buscará resultadoProbar.html
    }

    @GetMapping("/procesarIps")
    public String procesarIps(
            @RequestParam(name = "ipSource") String ipSource,
            @RequestParam(name = "ipDest") String ipDest,
            @RequestParam(name = "store") Integer store,
            @RequestParam(name = "depto") Integer depto,
            @RequestParam(name = "etiquetas", required = false) String etiquetas,
            @RequestParam(name = "codigos", required = false) String codigos,
            @RequestParam(name = "imagenes", required = false) String imagenes,
            @RequestParam(name = "plu", required = false) String plu,
            @RequestParam(name = "sysparameters", required = false) String sysparameters,
            @RequestParam(name = "esAutoservicio", required = false) Boolean esAutoservicio,
            Model model
    )
    {
        System.out.println("===> Entró al método procesarIps");
        System.out.println("ipSource: " + ipSource);
        System.out.println("ipDest: " + ipDest);
        System.out.println("store: " + store);
        System.out.println("depto: " + depto);

        try {
            boolean ok = scaleWebService.procesarIp(ipSource, ipDest, etiquetas, codigos, imagenes, plu, store, depto, sysparameters, esAutoservicio);
            model.addAttribute("mensaje", ok ? "Carga aplicada correctamente" : "Falló la carga");
            model.addAttribute("ipInfo", "Balanza IP: " + ipDest);

        } catch (Exception e) {
            e.printStackTrace(); // Agrega esto para ver en consola qué pasa
            model.addAttribute("mensaje", "Error en la carga: " + e.getMessage());
        }

        return "resultado";
    }


    @GetMapping("/resultado-demo")
    public String resultadoDemo(Model model) {
        model.addAttribute("mensaje", "Carga aplicada correctamente");
        model.addAttribute("ipInfo", "Balanza IP: 10.105.197.19"); // Cambia la IP según necesites
        return "resultado";
    }

    @GetMapping("/configuraciones")
    public String configuraciones(Model model) throws IOException {

        // 1. Traer las balanzas en formato JSON
        String balanzasJson = scaleWebService.obtenerBalanzas("HPRT");

        // 2. Convertir JSON a lista de objetos Scale
        Type listType = new TypeToken<List<Scale>>() {}.getType();
        List<Scale> lista = new Gson().fromJson(balanzasJson, listType);

        // 3. Testear conexión (ping) y marcar status
//        for (Scale scale : lista) {
//            if (!ConnectionTest.sendPingRequest(scale.getiP_Balanza())) {
//                scale.setStatus("0");
//            } else {
//                scale.setStatus("1");
//            }
//        }

        // 4. Pasar la lista al modelo
        model.addAttribute("balanzas", lista);

        return "configuraciones"; // thymeleaf -> configuraciones.html
    }

    @PostMapping("/configuraciones/guardar")
    public String guardarIndividual(@RequestParam("ipBalanza") String ipBalanza,
                                    @RequestParam("usuario") String usuario,
                                    @RequestParam("password") String password,
                                    @RequestParam("rolInd") int rolInd,
                                    RedirectAttributes redirectAttributes) {


        boolean ok = scaleWebService.guardarUsuario(ipBalanza, usuario, password, rolInd);
        if (ok) {
            redirectAttributes.addFlashAttribute("msg", "Usuario guardado correctamente en " + ipBalanza);
        } else {
            redirectAttributes.addFlashAttribute("error", "Error al guardar usuario en " + ipBalanza);
        }

        return "redirect:/configuraciones";
    }


    @PostMapping("/configuraciones/guardarMasiva")
    public String guardarMasiva(@RequestParam int rol,
                                @RequestParam("configFile") MultipartFile file,
                                RedirectAttributes redirectAttributes) {

        // Lógica para procesar archivo masivo
        //boolean ok = configuracionService.guardarUsuariosMasivos(file, rol);
        boolean ok = true;
        if (ok) {
            redirectAttributes.addFlashAttribute("msg", "Carga masiva realizada correctamente");
        } else {
            redirectAttributes.addFlashAttribute("error", "Error en la carga masiva");
        }

        return "redirect:/configuraciones";
    }


    @PostMapping("/configuraciones/guardarBalanzasMasivas")
    public String guardarBalanzasMasivas(
            @RequestParam("balanzasFile") MultipartFile balanzasFile,
            RedirectAttributes redirectAttrs) {
        try {
            leerExcelBalanzas(balanzasFile.getInputStream());

            redirectAttrs.addFlashAttribute("msg",
                    "Archivo procesado correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error",
                    "Error al procesar el archivo: " + e.getMessage());
        }
        return "redirect:/configuraciones";
    }

    private void leerExcelBalanzas(InputStream inputStream) throws Exception {
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        for (int i = 1; i <= sheet.getLastRowNum(); i++) { // saltar cabecera
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String formato        = getCellValue(row.getCell(0));
            String store          = getCellValue(row.getCell(1));
            String nombre         = getCellValue(row.getCell(2));
            String departamento   = getCellValue(row.getCell(3));
            String ip             = getCellValue(row.getCell(4));
            String numeroSerie    = getCellValue(row.getCell(5));
            String marca          = getCellValue(row.getCell(6));
            String modelo         = getCellValue(row.getCell(7));
            String autoservicio   = getCellValue(row.getCell(8));
            String dual           = getCellValue(row.getCell(9));
            String cargaMaestra   = getCellValue(row.getCell(10));
            String cargaLayout    = getCellValue(row.getCell(11));



            Scale scale = new Scale();
            scale.setFormato(formato);
            scale.setStore(Integer.parseInt(store));
            scale.setNombre(nombre);
            scale.setDepartamento(Integer.parseInt(departamento));
            scale.setiP_Balanza(ip);
            scale.setNumeroSerie(numeroSerie);
            scale.setMarca(marca);
            scale.setModelo(modelo);
            scale.setEsAutoservicio(Boolean.parseBoolean(autoservicio));
            scale.setEsDual(Boolean.parseBoolean(dual));
            scale.setCargaMaestra(Boolean.parseBoolean(cargaMaestra));
            scale.setCargaLayout(Boolean.parseBoolean(cargaLayout));


            scaleWebService.cargaMasiva(scale);




        }

        workbook.close();
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }











}