package rescuehub.model;
public record Match(int id, int lostId, int foundId, int score, MatchStatus status,
                    String createdAt, String decidedAt) { }
