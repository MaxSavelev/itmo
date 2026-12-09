package lab3;

import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public final class CheckHistory implements Serializable {
    private static final String ATTRIBUTE = "checkHistory";

    private final List<CheckResult> results = new ArrayList<>();

    static CheckHistory find(HttpSession session) {
        return session == null ? null : (CheckHistory) session.getAttribute(ATTRIBUTE);
    }

    static synchronized CheckHistory getOrCreate(HttpSession session) {
        CheckHistory history = find(session);
        if (history == null) {
            history = new CheckHistory();
            session.setAttribute(ATTRIBUTE, history);
        }
        return history;
    }

    synchronized void add(CheckResult result) {
        results.add(result);
    }

    public synchronized List<CheckResult> getResults() {
        return List.copyOf(results);
    }

    synchronized Integer getLastRadius() {
        return results.isEmpty() ? null : results.get(results.size() - 1).getR();
    }
}
