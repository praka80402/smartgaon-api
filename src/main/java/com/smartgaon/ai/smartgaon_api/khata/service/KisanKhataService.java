package com.smartgaon.ai.smartgaon_api.khata.service;

import com.smartgaon.ai.smartgaon_api.khata.entity.KisanKhataEntry;
import com.smartgaon.ai.smartgaon_api.khata.entity.KisanKhataSettings;
import com.smartgaon.ai.smartgaon_api.khata.repository.KisanKhataEntryRepository;
import com.smartgaon.ai.smartgaon_api.khata.repository.KisanKhataSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KisanKhataService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_EXPORT_ROWS = 5000;

    private final KisanKhataEntryRepository entryRepository;
    private final KisanKhataSettingsRepository settingsRepository;

    private String normalizeFilter(String value) {
        if (value == null || value.isBlank() || "all".equalsIgnoreCase(value.trim())) {
            return null;
        }
        return value.trim();
    }

    public Map<String, Object> getUserKhata(Long userId, int page, int size, String type, String season, String crop) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(MAX_PAGE_SIZE, Math.max(1, size));

        String normType = normalizeFilter(type);
        String normSeason = normalizeFilter(season);
        String normCrop = normalizeFilter(crop);

        Page<KisanKhataEntry> paged = entryRepository.findFilteredEntries(
                userId, normType, normSeason, normCrop, PageRequest.of(safePage, safeSize)
        );

        double totalExpense = ("income".equalsIgnoreCase(normType))
                ? 0.0
                : safeDouble(entryRepository.sumAmountByFilter(userId, "expense", normSeason, normCrop));
        double totalIncome = ("expense".equalsIgnoreCase(normType))
                ? 0.0
                : safeDouble(entryRepository.sumAmountByFilter(userId, "income", normSeason, normCrop));
        double netProfit = totalIncome - totalExpense;
        int marginPercent = totalIncome > 0 ? (int) Math.round((netProfit / totalIncome) * 100.0) : 0;

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalExpense", totalExpense);
        summary.put("totalIncome", totalIncome);
        summary.put("netProfit", netProfit);
        summary.put("marginPercent", marginPercent);

        List<String> crops = entryRepository.findDistinctCropsByUserId(userId);
        KisanKhataSettings settings = settingsRepository.findById(userId).orElse(null);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("entries", paged.getContent());
        result.put("page", paged.getNumber());
        result.put("size", paged.getSize());
        result.put("totalElements", paged.getTotalElements());
        result.put("totalPages", paged.getTotalPages());
        result.put("hasNext", paged.hasNext());
        result.put("summary", summary);
        result.put("crops", crops);
        result.put("kccLimit", settings != null && settings.getKccLimit() != null ? settings.getKccLimit() : 0.0);
        result.put("kccDueDate", settings != null && settings.getKccDueDate() != null ? settings.getKccDueDate() : "");
        return result;
    }

    public List<KisanKhataEntry> getExportEntries(Long userId, String type, String season, String crop) {
        return entryRepository.findFilteredEntries(
                userId,
                normalizeFilter(type),
                normalizeFilter(season),
                normalizeFilter(crop),
                PageRequest.of(0, MAX_EXPORT_ROWS)
        ).getContent();
    }

    private double safeDouble(Double val) {
        return val != null ? val : 0.0;
    }

    public KisanKhataEntry addEntry(Long userId, Map<String, Object> body) {
        String type = String.valueOf(body.getOrDefault("type", "expense")).trim().toLowerCase();
        if (!"expense".equals(type) && !"income".equals(type)) {
            throw new IllegalArgumentException("type must be 'expense' or 'income'");
        }

        String crop = String.valueOf(body.getOrDefault("crop", "")).trim();
        if (crop.isEmpty()) {
            throw new IllegalArgumentException("crop is required");
        }

        double amount;
        try {
            amount = Double.parseDouble(String.valueOf(body.get("amount")));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Valid amount is required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }

        String entryDate = String.valueOf(body.getOrDefault("date", LocalDate.now().toString())).trim();
        if (entryDate.isEmpty()) {
            entryDate = LocalDate.now().toString();
        }
        String season = String.valueOf(body.getOrDefault("season", "Rabi")).trim();
        if (season.isEmpty()) {
            season = "Rabi";
        }
        String category = String.valueOf(body.getOrDefault("category", "General")).trim();
        if (category.isEmpty()) {
            category = "General";
        }
        String note = body.get("note") != null ? String.valueOf(body.get("note")).trim() : "-";
        if (note.isEmpty()) {
            note = "-";
        }

        KisanKhataEntry entry = KisanKhataEntry.builder()
                .userId(userId)
                .entryDate(entryDate)
                .crop(crop)
                .season(season)
                .type(type)
                .category(category)
                .amount(amount)
                .note(note)
                .build();

        return entryRepository.save(entry);
    }

    public boolean deleteEntry(Long userId, Long entryId) {
        return entryRepository.findByIdAndUserId(entryId, userId)
                .map(entry -> {
                    entryRepository.delete(entry);
                    return true;
                })
                .orElse(false);
    }

    public KisanKhataSettings updateKccSettings(Long userId, Double kccLimit, String kccDueDate) {
        double safeLimit = (kccLimit != null && kccLimit >= 0) ? kccLimit : 0.0;
        String cleanDueDate = (kccDueDate != null) ? kccDueDate.trim() : "";

        KisanKhataSettings settings = settingsRepository.findById(userId)
                .orElse(KisanKhataSettings.builder().userId(userId).build());
        settings.setKccLimit(safeLimit);
        settings.setKccDueDate(cleanDueDate);
        return settingsRepository.save(settings);
    }
}
