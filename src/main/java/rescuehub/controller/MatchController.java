package rescuehub.controller;
import rescuehub.service.MatchService;
public final class MatchController {
    private final MatchService service;
    public MatchController(MatchService service) { this.service=service; }
    public MatchService.Snapshot snapshot() throws Exception { return service.snapshot(); }
    public void search(Integer id) throws Exception { service.search(id); }
    public void confirm(int id) throws Exception { service.confirm(id); }
    public void reject(int id) throws Exception { service.reject(id); }
}
