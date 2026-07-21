package controller;

import model.SystemSettings;
import repository.SystemSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SystemSettingsController {

    @Autowired
    private SystemSettingsRepository settingsRepository;
    @GetMapping("/cost")
    public ResponseEntity<Double> getCostPerKm() {
        SystemSettings settings = settingsRepository.findById(1)
                .orElseGet(() -> {
                    SystemSettings defaultSettings = new SystemSettings();
                    defaultSettings.setId(1);
                    defaultSettings.setCostPerKm(7.0);
                    return settingsRepository.save(defaultSettings);
                });
        return ResponseEntity.ok(settings.getCostPerKm());
    }
    @PostMapping("/cost")
    public ResponseEntity<?> updateCostPerKm(@RequestBody Map<String, Double> payload) {
        Double newCost = payload.get("costPerKm");
        if (newCost == null || newCost <= 0) {
            return ResponseEntity.badRequest().body("Geçerli bir fiyat giriniz.");
        }

        SystemSettings settings = settingsRepository.findById(1)
                .orElse(new SystemSettings());
        settings.setId(1);
        settings.setCostPerKm(newCost);
        settingsRepository.save(settings);

        return ResponseEntity.ok(Map.of("message", "KM birim fiyatı başarıyla güncellendi.", "costPerKm", newCost));
    }
    @Autowired
    private repository.DiscountCouponRepository couponRepository;
    @PostMapping("/coupons")
    public ResponseEntity<?> createCoupon(@RequestBody model.DiscountCoupon coupon) {
        if (coupon.getCode() == null || coupon.getCode().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Kupon kodu boş olamaz!");
        }
        if (coupon.getDiscountPercent() == null || coupon.getDiscountPercent() <= 0) {
            return ResponseEntity.badRequest().body("Geçerli bir indirim yüzdesi giriniz!");
        }

        coupon.setCode(coupon.getCode().toUpperCase().trim());
        coupon.setUsedCount(0);

        try {
            model.DiscountCoupon saved = couponRepository.save(coupon);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Bu kupon kodu zaten mevcut!");
        }
    }
    @GetMapping("/coupons")
    public ResponseEntity<?> getAllCoupons() {
        return ResponseEntity.ok(couponRepository.findAll());
    }

    @GetMapping("/coupons/validate")
    public ResponseEntity<?> validateCoupon(@RequestParam("code") String code) {
        if (code == null || code.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Lütfen bir kupon kodu giriniz.");
        }

        String cleanCode = code.toUpperCase().trim();
        return couponRepository.findByCode(cleanCode)
                .map(coupon -> {
                    if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
                        return ResponseEntity.badRequest().body("Bu kuponun kullanım limiti dolmuştur!");
                    }
                    return ResponseEntity.ok(coupon); // Kupon geçerli ise kupon nesnesini dön
                })
                .orElseGet(() -> ResponseEntity.badRequest().body("Geçersiz veya bulunamayan kupon kodu!"));
    }
}
