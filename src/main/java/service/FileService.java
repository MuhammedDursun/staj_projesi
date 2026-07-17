package service;

import model.VehicleData;
import model.User;
import repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;


@Service
public class FileService {

    private final VehicleRepository vehicleRepository;

    public FileService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public int processAndSaveFile(MultipartFile file, User user) throws Exception {
        int savedCount = 0;
        String sessionId = UUID.randomUUID().toString();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String satir;

            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;

                String[] veriler = satir.split("\\|");
                if (veriler.length == 4) {
                    VehicleData data = new VehicleData();
                    data.setxKoordinat(veriler[0].trim());
                    data.setyKoordinat(veriler[1].trim());

                    String[] tarihSaatParcalari = veriler[2].trim().split(" ");
                    String[] tarihBilesenleri = tarihSaatParcalari[0].split("\\.");
                    String formatliTarih = tarihBilesenleri[2] + "-" + tarihBilesenleri[1] + "-" + tarihBilesenleri[0];
                    data.setDateTime(formatliTarih + " " + tarihSaatParcalari[1]);

                    data.setPlaka(veriler[3].trim().replace("-", ""));
                    data.setUser(user);
                    data.setRouteSession(sessionId);

                    vehicleRepository.save(data);
                    savedCount++;
                }
            }
        }
        return savedCount;
    }
}