package org.example.hrms.controller;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.model.Holiday;
import org.example.hrms.repository.HolidayRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/holidays")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class HolidayController {

    private final HolidayRepository holidayRepository;

    @PostConstruct
    public void seedInitialHolidays() {
        if (holidayRepository.count() == 0) {
            int currentYear = LocalDate.now().getYear();
            List<Holiday> initialHolidays = List.of(
                    Holiday.builder().name("New Year's Day").holidayDate(LocalDate.of(currentYear, 1, 1)).dayOfWeek("Monday").type("Public").description("Global New Year Celebration").build(),
                    Holiday.builder().name("Republic Day").holidayDate(LocalDate.of(currentYear, 1, 26)).dayOfWeek("Friday").type("National").description("Honoring Constitution of India").build(),
                    Holiday.builder().name("Holi Festival").holidayDate(LocalDate.of(currentYear, 3, 25)).dayOfWeek("Monday").type("Public").description("Festival of Colours and Spring").build(),
                    Holiday.builder().name("Good Friday").holidayDate(LocalDate.of(currentYear, 3, 29)).dayOfWeek("Friday").type("Public").description("Christian Religious Observance").build(),
                    Holiday.builder().name("Eid ul-Fitr").holidayDate(LocalDate.of(currentYear, 4, 11)).dayOfWeek("Thursday").type("Public").description("End of Ramadan").build(),
                    Holiday.builder().name("Independence Day").holidayDate(LocalDate.of(currentYear, 8, 15)).dayOfWeek("Thursday").type("National").description("Commemoration of Nation's Freedom").build(),
                    Holiday.builder().name("Gandhi Jayanti").holidayDate(LocalDate.of(currentYear, 10, 2)).dayOfWeek("Wednesday").type("National").description("Mahatma Gandhi Birthday").build(),
                    Holiday.builder().name("Dussehra (Vijayadashami)").holidayDate(LocalDate.of(currentYear, 10, 12)).dayOfWeek("Saturday").type("Public").description("Victory of Good over Evil").build(),
                    Holiday.builder().name("Diwali (Deepavali)").holidayDate(LocalDate.of(currentYear, 11, 1)).dayOfWeek("Friday").type("National").description("Festival of Lights and Prosperity").build(),
                    Holiday.builder().name("Guru Nanak Jayanti").holidayDate(LocalDate.of(currentYear, 11, 15)).dayOfWeek("Friday").type("Optional").description("Birth anniversary of Guru Nanak Dev Ji").build(),
                    Holiday.builder().name("Christmas Day").holidayDate(LocalDate.of(currentYear, 12, 25)).dayOfWeek("Wednesday").type("Public").description("Christmas Observance").build()
            );
            holidayRepository.saveAll(initialHolidays);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Holiday>>> getAllHolidays() {
        List<Holiday> holidays = holidayRepository.findAllByOrderByHolidayDateAsc();
        return ResponseEntity.ok(new ApiResponse<>("success", "Holidays loaded", holidays));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<Holiday>>> getUpcomingHolidays() {
        List<Holiday> holidays = holidayRepository.findByHolidayDateGreaterThanEqualOrderByHolidayDateAsc(LocalDate.now());
        return ResponseEntity.ok(new ApiResponse<>("success", "Upcoming holidays loaded", holidays));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Holiday>> addHoliday(@RequestBody Holiday holiday) {
        if (holiday.getHolidayDate() != null) {
            holiday.setDayOfWeek(holiday.getHolidayDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        if (holiday.getType() == null || holiday.getType().isBlank()) {
            holiday.setType("Public");
        }
        Holiday saved = holidayRepository.save(holiday);
        return ResponseEntity.ok(new ApiResponse<>("success", "Holiday added successfully", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Holiday>> updateHoliday(@PathVariable Long id, @RequestBody Holiday holiday) {
        Holiday existing = holidayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Holiday not found with id: " + id));

        existing.setName(holiday.getName());
        existing.setHolidayDate(holiday.getHolidayDate());
        if (holiday.getHolidayDate() != null) {
            existing.setDayOfWeek(holiday.getHolidayDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        existing.setType(holiday.getType());
        existing.setDescription(holiday.getDescription());

        Holiday saved = holidayRepository.save(existing);
        return ResponseEntity.ok(new ApiResponse<>("success", "Holiday updated successfully", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHoliday(@PathVariable Long id) {
        holidayRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Holiday deleted successfully", null));
    }
}
