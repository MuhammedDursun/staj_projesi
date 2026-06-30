package controller;

import model.VehicleData;
import repository.VehicleRepository;
import service.FileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
public class VehicleController {

    private final FileService fileService;
    private final VehicleRepository vehicleRepository;

    // Her iki bağımlılığı da kurallara uygun şekilde constructor üzerinden enjekte ediyoruz
    public VehicleController(FileService fileService, VehicleRepository vehicleRepository) {
        this.fileService = fileService;
        this.vehicleRepository = vehicleRepository;
    }

    // Ana sayfa: Harita ve dosya yükleme arayüzünü tarayıcıya basar
    @GetMapping("/")
    public String index() {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>Arac Rota Takip Sistemi</title>\n" +
                "    \n" +
                "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />\n" +
                "    <script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n" +
                "    <style>\n" +
                "        html, body { margin: 0; padding: 0; width: 100%; height: 100%; font-family: Arial, sans-serif; }\n" +
                "        #main-container { display: flex; width: 100%; height: 100vh; }\n" +
                "        #sidebar { width: 300px; background: #ffffff; padding: 20px; box-shadow: 2px 0 15px rgba(0,0,0,0.1); z-index: 1000; box-sizing: border-box; }\n" +
                "        #map { flex-grow: 1; height: 100%; background: #e5e3df; }\n" +
                "        .btn { background: #007bff; color: white; border: none; padding: 12px; border-radius: 5px; cursor: pointer; width: 100%; font-size: 14px; margin-top: 15px; font-weight: bold; }\n" +
                "        .btn:hover { background: #0056b3; }\n" +
                "        .file-box { border: 2px dashed #007bff; padding: 20px; background: #e9f3ff; border-radius: 5px; text-align: center; margin-top: 10px; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "\n" +
                "<div id=\"main-container\">\n" +
                "    <div id=\"sidebar\">\n" +
                "        <h2>Araç Takip</h2>\n" +
                "        <hr/>\n" +
                "        <p><b>1. Dosya Yükle</b></p>\n" +
                "        <form action=\"/upload\" method=\"post\" enctype=\"multipart/form-data\">\n" +
                "            <div class=\"file-box\">\n" +
                "                <input type=\"file\" name=\"file\" accept=\".txt\" required />\n" +
                "            </div>\n" +
                "            <button type=\"submit\" class=\"btn\">Veritabanına Kaydet</button>\n" +
                "        </form>\n" +
                "        <hr style=\"margin-top:25px;\"/>\n" +
                "        <p><b>2. Rota Gösterimi</b></p>\n" +
                "        <button onclick=\"rotayiCiz()\" class=\"btn\" style=\"background:#28a745;\">Haritada Rotayı Göster</button>\n" +
                "    </div>\n" +
                "    \n" +
                "    \n" +
                "    <div id=\"map\"></div>\n" +
                "</div>\n" +
                "\n" +
                "<script>\n" +
                "    // 1. Haritayı başlat (Türkiye merkezli)\n" +
                "    var map = L.map('map').setView([38.9637, 35.2433], 6);\n" +
                "    \n" +
                "    // 2. Harita grafiklerini yükle\n" +
                "    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "        maxZoom: 19,\n" +
                "        attribution: '© OpenStreetMap'\n" +
                "    }).addTo(map);\n" +
                "    \n" +
                "    // 3. Koordinatları Çeken Fonksiyon\n" +
                "    function rotayiCiz() {\n" +
                "        fetch('/api/koordinatlar')\n" +
                "            .then(response => response.json())\n" +
                "            .then(data => {\n" +
                "                if (!data || data.length === 0) {\n" +
                "                    alert('Çizilecek veri bulunamadı! Önce dosya yükleyin.');\n" +
                "                    return;\n" +
                "                }\n" +
                "                var rotaNoktalari = [];\n" +
                "                data.forEach(function(arac) {\n" +
                "                    var lat = parseFloat(arac.xkoordinat || arac.X_kordinat || arac.xKoordinat);\n" +
                "                    var lng = parseFloat(arac.ykoordinat || arac.Y_kordinat || arac.yCoordinate || arac.yKoordinat);\n" +
                "                    if (!isNaN(lat) && !isNaN(lng)) {\n" +
                "                        rotaNoktalari.push([lat, lng]);\n" +
                "                        L.marker([lat, lng]).addTo(map)\n" +
                "                         .bindPopup('<b>Plaka:</b> ' + (arac.plaka || 'Bilinmiyor') + '<br><b>Zaman:</b> ' + (arac.dateTime || 'Yok'));\n" +
                "                    }\n" +
                "                });\n" +
                "                if (rotaNoktalari.length > 0) {\n" +
                "                    var polyline = L.polyline(rotaNoktalari, {color: 'red', weight: 5}).addTo(map);\n" +
                "                    map.fitBounds(polyline.getBounds());\n" +
                "                } else {\n" +
                "                    alert('Geçerli enlem/boylam bulunamadı!');\n" +
                "                }\n" +
                "            }).catch(err => alert('API Hatası: ' + err));\n" +
                "    }\n" +
                "</script>\n" +
                "</body>\n" +
                "</html>";
    }

    // JavaScript harita motorunun koordinat verilerini çekeceği JSON servis ucu
    @org.springframework.web.bind.annotation.CrossOrigin
    @GetMapping("/api/koordinatlar")
    public java.util.List<model.VehicleData> getKoordinatlar() {
        try {
            return vehicleRepository.findAllOrderByDateTimeAsc();
        } catch (Exception e) {
            System.out.println("Veritabanından koordinat çekilirken hata oluştu: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
    // Dosya gönderildiğinde çalışan işleme merkezi
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return "<h3>Kayıt Başarısız: Dosya seçilmedi!</h3><a href='/'>Geri Dön</a>";
        }

        try {
            int count = fileService.processAndSaveFile(file);
            return "<h3>Başarıyla Kaydedildi!</h3><p>Toplam " + count + " adet araç bilgisi XAMPP veritabanına eklendi.</p><a href='/'>Geri Dön</a>";
        } catch (Exception e) {
            return "<h3>Kayıt Başarısız!</h3><p>Hata Detayı: " + e.getMessage() + "</p><a href='/'>Geri Dön</a>";
        }
    }
}