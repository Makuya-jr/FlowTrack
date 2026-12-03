package io.github.makuyajr.flowtrack;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final List<Report> reports = new CopyOnWriteArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @PostMapping
    public Report createReport(@RequestBody Report report) {
        report.setId(nextId.getAndIncrement());
        report.setStatus(ReportSatus.REPORTED);
        report.setReportedAt(LocalDateTime.now());
        reports.add(report);
        return report;
    }

    @GetMapping
    public List<Report> getAllReports() {
        return reports;
    }
    @PatchMapping("/{id}/status")
public Report updateStatus(@PathVariable Long id, @RequestParam ReportSatus status) {
    Report report = reports.stream()
            .filter(r -> r.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));

    report.setStatus(status);
    if (status == ReportSatus.FIXED) {
        report.setFixedAt(LocalDateTime.now());
    }
    return report;
}
}
