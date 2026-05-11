package com.assist.server.controller;

import com.assist.server.model.dto.StatusUpdateTask;
import com.assist.server.service.AidService;
import com.assist.server.service.PlaceSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PlaceSyncService placeSyncService;
    private final AidService aidService;

    @PostMapping("/sync-places")
    public ResponseEntity<?> syncPlaces() {
        try {
            System.out.println(">>> Запит на синхронізацію отримано...");

            int count = placeSyncService.syncAllPlaces();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Синхронізація завершена успішно",
                    "processed_items", count
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "Помилка під час синхронізації: " + e.getMessage()
            ));
        }
    }

    @PatchMapping("/applications/{appId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long appId,
            @RequestBody StatusUpdateTask task
    ) {
        aidService.updateApplicationStatus(appId, task.getStatus(), task.getComment());
        return ResponseEntity.ok("Статус оновлено, юзер отримає сповіщення!");
    }
}
