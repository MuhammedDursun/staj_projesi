package controller;

import model.VehicleData;
import model.User;
import repository.VehicleRepository;
import repository.UserRepository;
import service.FileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.Map;

import java.util.List;
import java.util.ArrayList;

@RestController
public class VehicleController {

    private final FileService fileService;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    public VehicleController(FileService fileService, VehicleRepository vehicleRepository, UserRepository userRepository) {
        this.fileService = fileService;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }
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
                "        \n" +
                "        /* Sol panel dikey kaydırma özellikli */\n" +
                "        #sidebar { width: 300px; min-width: 300px; background: #ffffff; padding: 20px; box-shadow: 2px 0 15px rgba(0,0,0,0.1); z-index: 1000; box-sizing: border-box; overflow-y: auto; height: 100vh; }\n" +
                "        #map { flex-grow: 1; height: 100%; background: #e5e3df; }\n" +
                "        .btn { background: #007bff; color: white; border: none; padding: 12px; border-radius: 5px; cursor: pointer; width: 100%; font-size: 14px; margin-top: 15px; font-weight: bold; transition: 0.2s; }\n" +
                "        .btn:hover { background: #0056b3; }\n" +
                "        .file-box { border: 2px dashed #007bff; padding: 20px; background: #e9f3ff; border-radius: 5px; text-align: center; margin-top: 10px; }\n" +
                "        .input-field { width: 100%; padding: 10px; margin-top: 8px; border: 1px solid #ccc; border-radius: 5px; box-sizing: border-box; font-size: 14px; }\n" +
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
                "        \n" +
                "        <hr style=\"margin-top:25px;\"/>\n" +
                "        <p><b>2. Rota Gösterimi</b></p>\n" +
                "        \n" +
                "        <!-- Dinamik Rota Seçim Menüsü -->\n" +
                "        <label for=\"route-select\" style=\"font-size:12px; font-weight:bold; color:#555;\">Geçmiş Rotalarınız:</label>\n" +
                "        <select id=\"route-select\" class=\"input-field\">\n" +
                "            <option value=\"\">-- En Son Yüklenen Rota --</option>\n" +
                "        </select>\n" +
                "        \n" +
                "        <button onclick=\"rotayiCiz()\" class=\"btn\" style=\"background:#28a745;\">Haritada Rotayı Göster</button>\n" +
                "        \n" +
                "        <!-- DOĞRUDAN PANELİN ALTINA EKLENEN ADMİN ALANI -->\n" +
                "        <div id=\"admin-panel\" style=\"display: none;\">\n" +
                "            <hr style=\"margin-top:25px;\"/>\n" +
                "            <p><b>3. Yeni Kullanıcı Ekle (Admin)</b></p>\n" +
                "            <input type=\"text\" id=\"new-username\" class=\"input-field\" placeholder=\"Kullanıcı Adı\">\n" +
                "            <input type=\"password\" id=\"new-password\" class=\"input-field\" placeholder=\"Şifre\">\n" +
                "            <select id=\"new-role\" class=\"input-field\" style=\"background: white;\">\n" +
                "                <option value=\"EMPLOYEE\">EMPLOYEE (Çalışan)</option>\n" +
                "                <option value=\"ADMIN\">ADMIN (Yönetici)</option>\n" +
                "            </select>\n" +
                "            <button onclick=\"createNewUser()\" class=\"btn\" style=\"background:#17a2b8;\">Kullanıcıyı Kaydet</button>\n" +
                "            <div id=\"admin-status-msg\" style=\"font-size: 13px; text-align: center; margin-top: 10px; font-weight: bold;\"></div>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "    \n" +
                "    <div id=\"map\"></div>\n" +
                "</div>\n" +
                "\n" +
                "<script>\n" +
                "    // Global Harita Değişkenleri\n" +
                "    var map = L.map('map').setView([38.9637, 35.2433], 6);\n" +
                "    var markerGroup = L.layerGroup().addTo(map);\n" +
                "    var routeLine = null;\n" +
                "    \n" +
                "    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "        maxZoom: 19,\n" +
                "        attribution: '© OpenStreetMap'\n" +
                "    }).addTo(map);\n" +
                "    \n" +
                "    // Sayfa Yüklendiğinde Otomatik Çalışan Yapı\n" +
                "    var userRole = localStorage.getItem(\"user_role\") || \"EMPLOYEE\";\n" +
                "    if (userRole.toUpperCase() === \"ADMIN\") {\n" +
                "        document.getElementById(\"admin-panel\").style.display = \"block\";\n" +
                "    }\n" +
                "    \n" +
                "    // Rotaları dropdown menüsüne yükle\n" +
                "    loadRoutesToDropdown();\n" +
                "\n" +
                "    // Dinamik Rotaları Çekip Menüye Basma\n" +
                "    function loadRoutesToDropdown() {\n" +
                "        var token = localStorage.getItem(\"jwt_token\");\n" +
                "        var selectMenu = document.getElementById(\"route-select\");\n" +
                "        \n" +
                "        fetch('/api/rotalar', {\n" +
                "            headers: { 'Authorization': 'Bearer ' + token }\n" +
                "        })\n" +
                "        .then(response => response.json())\n" +
                "        .then(data => {\n" +
                "            // Başlangıç seçeneğini temizleme, üzerine ekle\n" +
                "            selectMenu.innerHTML = '<option value=\"\">-- En Son Yüklenen Rota --</option>';\n" +
                "            \n" +
                "            data.forEach(function(route) {\n" +
                "                // route[0]: routeSession, route[1]: plaka, route[2]: dateTime, route[3]: username (eğer admin ise)\n" +
                "                var session = route[0];\n" +
                "                var plaka = route[1] || \"Bilinmeyen Plaka\";\n" +
                "                var tarih = route[2] || \"Tarih Yok\";\n" +
                "                var ekBilgi = route[3] ? \" (\" + route[3] + \")\" : \"\";\n" +
                "                \n" +
                "                var option = document.createElement(\"option\");\n" +
                "                option.value = session;\n" +
                "                option.text = plaka + \" - \" + tarih + ekBilgi;\n" +
                "                selectMenu.appendChild(option);\n" +
                "            });\n" +
                "        }).catch(err => console.error(\"Rota listesi yüklenirken hata:\", err));\n" +
                "    }\n" +
                "\n" +
                "    // Rota Çizme Fonksiyonu (Seçime Duyarlı)\n" +
                "    function rotayiCiz() {\n" +
                "        var token = localStorage.getItem(\"jwt_token\");\n" +
                "        var selectedSession = document.getElementById(\"route-select\").value;\n" +
                "        \n" +
                "        // Eğer bir rota seçildiyse parametre olarak ekle, yoksa boş git (varsayılan en sonuncuyu çeker)\n" +
                "        var url = '/api/koordinatlar';\n" +
                "        if (selectedSession) {\n" +
                "            url += '?sessionId=' + selectedSession;\n" +
                "        }\n" +
                "        \n" +
                "        fetch(url, {\n" +
                "            headers: { 'Authorization': 'Bearer ' + token }\n" +
                "        })\n" +
                "            .then(response => response.json())\n" +
                "            .then(data => {\n" +
                "                if (!data || data.length === 0) {\n" +
                "                    alert('Çizilecek veri bulunamadı! Önce dosya yükleyin.');\n" +
                "                    return;\n" +
                "                }\n" +
                "                \n" +
                "                // Eski çizimleri haritadan temizle\n" +
                "                markerGroup.clearLayers();\n" +
                "                if (routeLine) { map.removeLayer(routeLine); }\n" +
                "                \n" +
                "                var rotaNoktalari = [];\n" +
                "                data.forEach(function(arac, index) {\n" +
                "                    var lat = parseFloat(arac.xkoordinat || arac.X_kordinat || arac.xKoordinat);\n" +
                "                    var lng = parseFloat(arac.ykoordinat || arac.Y_kordinat || arac.yCoordinate || arac.yKoordinat);\n" +
                "                    if (!isNaN(lat) && !isNaN(lng)) {\n" +
                "                        rotaNoktalari.push([lat, lng]);\n" +
                "                        \n" +
                "                        // Sadece başlangıç ve bitiş noktalarına marker atalım, harita boğulmasın\n" +
                "                        if (index === 0) {\n" +
                "                            L.marker([lat, lng]).addTo(markerGroup)\n" +
                "                             .bindPopup('<b>Başlangıç Noktası</b><br><b>Plaka:</b> ' + (arac.plaka || 'Bilinmiyor') + '<br><b>Zaman:</b> ' + (arac.dateTime || 'Yok')).openPopup();\n" +
                "                        } else if (index === data.length - 1) {\n" +
                "                            L.marker([lat, lng]).addTo(markerGroup)\n" +
                "                             .bindPopup('<b>Varış Noktası</b><br><b>Zaman:</b> ' + (arac.dateTime || 'Yok'));\n" +
                "                        }\n" +
                "                    }\n" +
                "                });\n" +
                "                \n" +
                "                if (rotaNoktalari.length > 0) {\n" +
                "                    routeLine = L.polyline(rotaNoktalari, {color: 'blue', weight: 5, opacity: 0.7}).addTo(map);\n" +
                "                    map.fitBounds(routeLine.getBounds());\n" +
                "                } else {\n" +
                "                    alert('Geçerli enlem/boylam bulunamadı!');\n" +
                "                }\n" +
                "            }).catch(err => alert('API Hatası: ' + err));\n" +
                "    }\n" +
                "\n" +
                "    // Yeni Kullanıcı Ekleme Fonksiyonu\n" +
                "    function createNewUser() {\n" +
                "        var username = document.getElementById(\"new-username\").value.trim();\n" +
                "        var password = document.getElementById(\"new-password\").value.trim();\n" +
                "        var role = document.getElementById(\"new-role\").value;\n" +
                "        var adminStatus = document.getElementById(\"admin-status-msg\");\n" +
                "        var token = localStorage.getItem(\"jwt_token\");\n" +
                "\n" +
                "        if (!username || !password) {\n" +
                "            adminStatus.style.color = \"#f56565\";\n" +
                "            adminStatus.innerText = \"Lütfen tüm alanları doldurun!\";\n" +
                "            return;\n" +
                "        }\n" +
                "\n" +
                "        adminStatus.style.color = \"#007bff\";\n" +
                "        adminStatus.innerText = \"Kullanıcı oluşturuluyor...\";\n" +
                "        \n" +
                "        fetch('/api/admin/users', {\n" +
                "            method: 'POST',\n" +
                "            headers: {\n" +
                "                'Authorization': 'Bearer ' + token,\n" +
                "                'Content-Type': 'application/json'\n" +
                "            },\n" +
                "            body: JSON.stringify({\n" +
                "                username: username,\n" +
                "                password: password,\n" +
                "                role: role\n" +
                "            })\n" +
                "        })\n" +
                "        .then(response => {\n" +
                "            if (response.ok) {\n" +
                "                adminStatus.style.color = \"#28a745\";\n" +
                "                adminStatus.innerText = \"Kullanıcı başarıyla oluşturuldu!\";\n" +
                "                document.getElementById(\"new-username\").value = \"\";\n" +
                "                document.getElementById(\"new-password\").value = \"\";\n" +
                "            } else {\n" +
                "                adminStatus.style.color = \"#f56565\";\n" +
                "                adminStatus.innerText = \"Hata: Kullanıcı adı mevcut veya yetki yetersiz!\";\n" +
                "            }\n" +
                "        })\n" +
                "        .catch(err => {\n" +
                "            adminStatus.style.color = \"#f56565\";\n" +
                "            adminStatus.innerText = \"Bağlantı Hatası: \" + err;\n" +
                "        });\n" +
                "    }\n" +
                "</script>\n" +
                "</body>\n" +
                "</html>";
    }
    @CrossOrigin
    @GetMapping("/api/koordinatlar")
    public List<VehicleData> getKoordinatlar(@RequestParam(value = "sessionId", required = false) String sessionId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();

            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

            // 1. Eğer istekte belirli bir sessionId gönderildiyse doğrudan onu getir
            if (sessionId != null && !sessionId.trim().isEmpty()) {
                return vehicleRepository.findByRouteSessionOrderByDateTimeAsc(sessionId);
            }

            // 2. Eğer sessionId gönderilmediyse, yine eskisi gibi en son yüklenen seansı otomatik bul
            String latestSession = null;
            if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                latestSession = vehicleRepository.findLatestRouteSessionGlobal();
            } else {
                latestSession = vehicleRepository.findLatestRouteSessionByUser(currentUser);
            }

            if (latestSession == null) {
                return new ArrayList<>();
            }

            return vehicleRepository.findByRouteSessionOrderByDateTimeAsc(latestSession);

        } catch (Exception e) {
            System.out.println("Veritabanından koordinat çekilirken hata oluştu: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    // VehicleController.java içine eklenecek yeni endpoint:

    @GetMapping("/api/rotalar")
    public ResponseEntity<?> getRotalarim() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();

            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

            if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                // Admin sisteme yüklenmiş tüm kullanıcıların rotalarını görür
                return ResponseEntity.ok(vehicleRepository.findUniqueRoutesGlobal());
            } else {
                // Normal kullanıcı sadece kendi yüklediği rotaları görür
                return ResponseEntity.ok(vehicleRepository.findUniqueRoutesByUser(currentUser));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Rotalar alınırken hata oluştu: " + e.getMessage());
        }
    }
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "couponCode", required = false) String couponCode) {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Kayıt Başarısız: Dosya seçilmedi!"));
        }

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();

            User currentUser = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new RuntimeException("Giriş yapan kullanıcı bulunamadı!"));

            // FileService'e kupon kodunu da parametre olarak gönderiyoruz
            int count = fileService.processAndSaveFile(file, currentUser, couponCode);

            return ResponseEntity.ok(Map.of(
                    "message", "Başarıyla Kaydedildi!",
                    "savedCount", count,
                    "appliedCoupon", couponCode != null ? couponCode : "Yok"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Kayıt Başarısız! Hata Detayı: " + e.getMessage()));
        }
    }
}