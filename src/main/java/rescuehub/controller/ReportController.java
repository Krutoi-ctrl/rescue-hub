package rescuehub.controller;
import rescuehub.model.Report;
import rescuehub.service.ReportService;
public final class ReportController {
    private final ReportService service;
    public ReportController(ReportService service) { this.service=service; }
    public void save(Report report) throws Exception { service.save(report); }
    public void archive(int id) throws Exception { service.archive(id); }
}
